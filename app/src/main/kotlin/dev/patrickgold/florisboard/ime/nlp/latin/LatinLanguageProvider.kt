/*
 * Copyright (C) 2022-2025 The FlorisBoard Contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package dev.patrickgold.florisboard.ime.nlp.latin

import android.content.Context
import dev.patrickgold.florisboard.appContext
import dev.patrickgold.florisboard.ime.core.Subtype
import dev.patrickgold.florisboard.ime.editor.EditorContent
import dev.patrickgold.dzekiwolf.ime.nlp.latin.LatinWordDictionary
import dev.patrickgold.dzekiwolf.ime.nlp.latin.WordCorrection
import dev.patrickgold.florisboard.ime.nlp.SpellingProvider
import dev.patrickgold.florisboard.ime.nlp.SpellingResult
import dev.patrickgold.florisboard.ime.nlp.SuggestionCandidate
import dev.patrickgold.florisboard.ime.nlp.SuggestionProvider
import dev.patrickgold.florisboard.ime.nlp.WordSuggestionCandidate
import dev.patrickgold.florisboard.lib.devtools.flogDebug
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import org.florisboard.lib.android.readText
import org.florisboard.lib.kotlin.guardedByLock

class LatinLanguageProvider(context: Context) : SpellingProvider, SuggestionProvider {
    companion object {
        // Default user ID used for all subtypes, unless otherwise specified.
        // See `ime/core/Subtype.kt` Line 210 and 211 for the default usage
        const val ProviderId = "org.florisboard.nlp.providers.latin"

        // This conservative list prevents the most common profanity from being
        // offered when the user has disabled potentially offensive suggestions.
        // It is intentionally not presented as a comprehensive language filter.
        val COMMON_OFFENSIVE_WORDS = setOf(
            "asshole", "assholes", "bastard", "bastards", "bitch", "bitches",
            "bitchy", "damn", "damned", "dammit", "cunt", "cunts", "fuck",
            "fucked", "fucker", "fuckers", "fucking", "shit", "shits", "shitty",
        )
    }

    private val appContext by context.appContext()

    private val wordData = guardedByLock { mutableMapOf<String, LatinWordDictionary>() }

    override val providerId = ProviderId

    override suspend fun create() {
        // Here we initialize our provider, set up all things which are not language dependent.
    }

    override suspend fun preload(subtype: Subtype) = withContext(Dispatchers.IO) {
        // Load only dictionaries relevant to this keyboard subtype. The built-in
        // English and Russian dictionaries are bundled with WolfBoard.
        subtype.locales()
            .map { it.language.lowercase() }
            .distinct()
            .filter { it == "en" || it == "ru" }
            .forEach { language ->
                val isLoaded = wordData.withLock { it.containsKey(language) }
                if (!isLoaded) {
                    val dictionary = loadDictionary(language)
                    wordData.withLock { cache ->
                        if (!cache.containsKey(language)) {
                            cache[language] = dictionary
                        }
                    }
                }
            }
    }

    private fun loadDictionary(language: String): LatinWordDictionary {
        return when (language) {
            "en" -> {
                val rawData = appContext.assets.readText("ime/dict/data.json")
                val words = Json.decodeFromString(
                    MapSerializer(String.serializer(), Int.serializer()),
                    rawData,
                )
                LatinWordDictionary(words)
            }
            "ru" -> {
                val rawData = appContext.assets.readText("ime/dict/ru.tsv")
                val words = rawData.lineSequence()
                    .mapNotNull { line ->
                        val columns = line.split('\t')
                        val word = columns.getOrNull(0)?.trim()?.lowercase().orEmpty()
                        val frequency = columns.getOrNull(1)?.toIntOrNull()
                        if (word.isBlank() || frequency == null) null else word to frequency
                    }
                    .toMap()
                LatinWordDictionary(words)
            }
            else -> LatinWordDictionary(emptyMap())
        }
    }

    private suspend fun dictionariesFor(subtype: Subtype): List<LatinWordDictionary> {
        val supportedLanguages = subtype.locales()
            .map { it.language.lowercase() }
            .filter { it == "en" || it == "ru" }
            .distinct()
        val missingDictionary = supportedLanguages.any { language ->
            wordData.withLock { !it.containsKey(language) }
        }
        if (missingDictionary) {
            preload(subtype)
        }
        return supportedLanguages.mapNotNull { language ->
            wordData.withLock { it[language] }
        }
    }

    override suspend fun spell(
        subtype: Subtype,
        word: String,
        precedingWords: List<String>,
        followingWords: List<String>,
        maxSuggestionCount: Int,
        allowPossiblyOffensive: Boolean,
        isPrivateSession: Boolean,
    ): SpellingResult {
        if (word.isBlank() || word.any {
                !it.isLetter() && it != '\'' && it != '’' && it != '-'
            }
        ) {
            return SpellingResult.unspecified()
        }

        val dictionaries = dictionariesFor(subtype)
        if (dictionaries.isEmpty()) return SpellingResult.unspecified()

        val locale = subtype.primaryLocale.base
        val normalizedWord = word.lowercase(locale)
        if (dictionaries.any { it.contains(normalizedWord) }) {
            return SpellingResult.validWord()
        }

        // The bundled Russian list is intentionally small (1,964 entries). Until
        // it is expanded, do not mark every unlisted Russian word as a typo.
        if (subtype.primaryLocale.language.equals("ru", ignoreCase = true)) {
            return SpellingResult.unspecified()
        }

        if (maxSuggestionCount <= 0) {
            return SpellingResult.typo(emptyArray())
        }

        // One edit is enough for short words; longer words can reasonably tolerate
        // two edits. Adjacent transpositions are handled by the OSA distance metric.
        val maxEditDistance = if (normalizedWord.length <= 4) 1 else 2
        val corrections = linkedMapOf<String, WordCorrection>()
        for (dictionary in dictionaries) {
            for (correction in dictionary.suggestCorrections(
                word = normalizedWord,
                limit = maxSuggestionCount * 8,
                maxEditDistance = maxEditDistance,
            )) {
                if (!allowPossiblyOffensive && correction.word in COMMON_OFFENSIVE_WORDS) continue
                val current = corrections[correction.word]
                if (current == null ||
                    correction.distance < current.distance ||
                    (correction.distance == current.distance && correction.frequency > current.frequency)
                ) {
                    corrections[correction.word] = correction
                }
            }
        }

        val suggestions = corrections.values
            .sortedWith(
                compareBy<WordCorrection> { it.distance }
                    .thenByDescending { it.frequency }
                    .thenBy { it.word.length }
                    .thenBy { it.word },
            )
            .take(maxSuggestionCount)
            .map { correction -> applyInputCase(correction.word, word, locale) }
            .toTypedArray()

        return SpellingResult.typo(
            suggestions = suggestions,
            isHighConfidenceResult = suggestions.isNotEmpty(),
        )
    }

    override suspend fun suggest(
        subtype: Subtype,
        content: EditorContent,
        maxCandidateCount: Int,
        allowPossiblyOffensive: Boolean,
        isPrivateSession: Boolean,
    ): List<SuggestionCandidate> {
        if (maxCandidateCount <= 0) return emptyList()

        val composingText = content.composingText
        if (composingText.isBlank() || composingText.any {
                !it.isLetter() && it != '\'' && it != '’'
            }
        ) {
            return emptyList()
        }

        val prefix = composingText.lowercase(subtype.primaryLocale.base)
        val dictionaries = dictionariesFor(subtype)
        if (dictionaries.isEmpty()) return emptyList()

        val matches = linkedMapOf<String, Int>()
        for (dictionary in dictionaries) {
            for ((word, frequency) in dictionary.suggest(prefix, maxCandidateCount * 8)) {
                if (!allowPossiblyOffensive && word in COMMON_OFFENSIVE_WORDS) continue
                matches[word] = maxOf(matches[word] ?: Int.MIN_VALUE, frequency)
            }
        }

        return matches.entries
            .sortedWith(
                compareByDescending<Map.Entry<String, Int>> { it.value }
                    .thenBy { it.key.length }
                    .thenBy { it.key },
            )
            .take(maxCandidateCount)
            .map { (word, frequency) ->
                WordSuggestionCandidate(
                    text = applyInputCase(word, composingText, subtype.primaryLocale.base),
                    confidence = (frequency / 255.0).coerceIn(0.0, 1.0),
                    isEligibleForAutoCommit = false,
                    sourceProvider = this,
                )
            }
    }

    private fun applyInputCase(word: String, input: String, locale: java.util.Locale): String {
        return when {
            input.isNotEmpty() && input.all { !it.isLetter() || it.isUpperCase() } ->
                word.uppercase(locale)
            input.firstOrNull()?.isUpperCase() == true ->
                word.replaceFirstChar { it.titlecase(locale) }
            else -> word
        }
    }

    override suspend fun notifySuggestionAccepted(subtype: Subtype, candidate: SuggestionCandidate) {
        // We can use flogDebug, flogInfo, flogWarning and flogError for debug logging, which is a wrapper for Logcat
        flogDebug { candidate.toString() }
    }

    override suspend fun notifySuggestionReverted(subtype: Subtype, candidate: SuggestionCandidate) {
        flogDebug { candidate.toString() }
    }

    override suspend fun removeSuggestion(subtype: Subtype, candidate: SuggestionCandidate): Boolean {
        flogDebug { candidate.toString() }
        return false
    }

    override suspend fun getListOfWords(subtype: Subtype): List<String> {
        return subtype.locales().flatMap { locale ->
            wordData.withLock { it[locale.language.lowercase()]?.words.orEmpty() }
        }.distinct()
    }

    override suspend fun getFrequencyForWord(subtype: Subtype, word: String): Double {
        return subtype.locales().maxOfOrNull { locale ->
            wordData.withLock { it[locale.language.lowercase()]?.frequency(word.lowercase()) ?: 0 } / 255.0
        } ?: 0.0
    }

    override suspend fun destroy() {
        // Here we have the chance to de-allocate memory and finish our work. However this might never be called if
        // the app process is killed (which will most likely always be the case).
    }
}
