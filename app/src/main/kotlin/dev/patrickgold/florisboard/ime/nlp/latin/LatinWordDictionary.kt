/*
 * Copyright (C) 2026 WolfBoard Contributors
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

import java.util.Locale
import kotlin.math.abs

/**
 * A correction produced by the bundled dictionary. Distance is used before
 * frequency so a less similar but common word cannot outrank a closer match.
 */
internal data class WordCorrection(
    val word: String,
    val frequency: Int,
    val distance: Int,
)

/**
 * Small immutable dictionary index used by WolfBoard's built-in word completion
 * and spell-check provider.
 */
internal class LatinWordDictionary(words: Map<String, Int>) {
    private val sortedWords = words.entries
        .asSequence()
        .filter { (word, frequency) -> word.isNotBlank() && frequency >= 0 }
        .map { (word, frequency) -> word.lowercase(Locale.ROOT) to frequency }
        .distinctBy { it.first }
        .sortedBy { it.first }
        .toList()

    private val wordsByLength = sortedWords.groupBy { it.first.length }

    val words: List<String> = sortedWords.map { it.first }

    fun contains(word: String): Boolean =
        sortedWords.binarySearchBy(word.lowercase(Locale.ROOT)) { it.first } >= 0

    fun frequency(word: String): Int =
        sortedWords.binarySearchBy(word.lowercase(Locale.ROOT)) { it.first }
            .takeIf { it >= 0 }
            ?.let { sortedWords[it].second }
            ?: 0

    fun suggest(prefix: String, limit: Int): List<Pair<String, Int>> {
        if (prefix.isBlank() || limit <= 0) return emptyList()

        val normalizedPrefix = prefix.lowercase(Locale.ROOT)
        var low = 0
        var high = sortedWords.size
        while (low < high) {
            val middle = (low + high) ushr 1
            if (sortedWords[middle].first < normalizedPrefix) {
                low = middle + 1
            } else {
                high = middle
            }
        }

        val matches = mutableListOf<Pair<String, Int>>()
        var index = low
        while (index < sortedWords.size) {
            val entry = sortedWords[index]
            if (!entry.first.startsWith(normalizedPrefix)) break
            if (entry.first != normalizedPrefix) {
                matches += entry.first to entry.second
            }
            index++
        }

        return matches
            .sortedWith(
                compareByDescending<Pair<String, Int>> { it.second }
                    .thenBy { it.first.length }
                    .thenBy { it.first },
            )
            .take(limit)
    }

    /**
     * Finds likely corrections using optimal-string-alignment distance, which
     * includes adjacent transpositions (for example, "hlelo" -> "hello").
     */
    fun suggestCorrections(
        word: String,
        limit: Int,
        maxEditDistance: Int,
    ): List<WordCorrection> {
        if (word.isBlank() || limit <= 0 || maxEditDistance <= 0) return emptyList()

        val normalizedWord = word.lowercase(Locale.ROOT)
        val candidates = mutableListOf<WordCorrection>()
        val minLength = (normalizedWord.length - maxEditDistance).coerceAtLeast(1)
        val maxLength = normalizedWord.length + maxEditDistance

        for (length in minLength..maxLength) {
            for ((candidate, frequency) in wordsByLength[length].orEmpty()) {
                if (candidate == normalizedWord) continue
                val distance = optimalStringAlignmentDistance(normalizedWord, candidate)
                if (distance in 1..maxEditDistance) {
                    candidates += WordCorrection(candidate, frequency, distance)
                }
            }
        }

        return candidates
            .sortedWith(
                compareBy<WordCorrection> { it.distance }
                    .thenByDescending { it.frequency }
                    .thenBy { it.word.length }
                    .thenBy { it.word },
            )
            .take(limit)
    }

    private fun optimalStringAlignmentDistance(left: String, right: String): Int {
        if (left == right) return 0
        if (abs(left.length - right.length) > maxOf(left.length, right.length)) {
            return maxOf(left.length, right.length)
        }

        var previousPrevious = IntArray(right.length + 1)
        var previous = IntArray(right.length + 1) { it }

        for (i in 1..left.length) {
            val current = IntArray(right.length + 1)
            current[0] = i
            for (j in 1..right.length) {
                val substitutionCost = if (left[i - 1] == right[j - 1]) 0 else 1
                var distance = minOf(
                    previous[j] + 1,
                    current[j - 1] + 1,
                    previous[j - 1] + substitutionCost,
                )
                if (
                    i > 1 && j > 1 &&
                    left[i - 1] == right[j - 2] &&
                    left[i - 2] == right[j - 1]
                ) {
                    distance = minOf(distance, previousPrevious[j - 2] + 1)
                }
                current[j] = distance
            }
            previousPrevious = previous
            previous = current
        }
        return previous[right.length]
    }
}
