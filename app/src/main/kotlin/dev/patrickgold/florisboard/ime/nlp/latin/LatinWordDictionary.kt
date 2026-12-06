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

/**
 * Small immutable dictionary index used by the built-in word completion provider.
 * Prefix lookup starts at a binary-searched position instead of scanning the
 * entire dictionary for every key press.
 */
internal class LatinWordDictionary(words: Map<String, Int>) {
    private val sortedWords = words.entries
        .asSequence()
        .filter { (word, frequency) -> word.isNotBlank() && frequency >= 0 }
        .sortedBy { it.key }
        .toList()

    val words: List<String> = sortedWords.map { it.key }

    fun frequency(word: String): Int =
        sortedWords.binarySearchBy(word) { it.key }
            .takeIf { it >= 0 }
            ?.let { sortedWords[it].value }
            ?: 0

    fun suggest(prefix: String, limit: Int): List<Pair<String, Int>> {
        if (prefix.isBlank() || limit <= 0) return emptyList()

        var low = 0
        var high = sortedWords.size
        while (low < high) {
            val middle = (low + high) ushr 1
            if (sortedWords[middle].key < prefix) {
                low = middle + 1
            } else {
                high = middle
            }
        }

        val matches = mutableListOf<Pair<String, Int>>()
        var index = low
        while (index < sortedWords.size) {
            val entry = sortedWords[index]
            if (!entry.key.startsWith(prefix)) break
            if (entry.key != prefix) {
                matches += entry.key to entry.value
            }
            index++
        }

        return matches
            .sortedWith(compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first.length }.thenBy { it.first })
            .take(limit)
    }
}
