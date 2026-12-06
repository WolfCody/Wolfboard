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

package dev.patrickgold.dzekiwolf.ime.nlp.latin

import java.util.Locale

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

        // Keep only the best K results while scanning the sorted prefix range.
        // This avoids allocating and sorting every completion for short prefixes.
        val ranking = compareByDescending<Pair<String, Int>> { it.second }
            .thenBy { it.first.length }
            .thenBy { it.first }
        val bestMatches = ArrayList<Pair<String, Int>>(minOf(limit, 32))

        var index = low
        while (index < sortedWords.size) {
            val entry = sortedWords[index]
            if (!entry.first.startsWith(normalizedPrefix)) break
            if (entry.first != normalizedPrefix) {
                val candidate = entry.first to entry.second
                var insertion = 0
                var upper = bestMatches.size
                while (insertion < upper) {
                    val middle = (insertion + upper) ushr 1
                    if (ranking.compare(bestMatches[middle], candidate) <= 0) {
                        insertion = middle + 1
                    } else {
                        upper = middle
                    }
                }
                if (insertion < limit) {
                    bestMatches.add(insertion, candidate)
                    if (bestMatches.size > limit) {
                        bestMatches.removeAt(limit)
                    }
                }
            }
            index++
        }

        return bestMatches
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
        // Allocate three reusable DP rows once per lookup instead of allocating
        // new IntArrays for every candidate word.
        val workspace = OsaWorkspace(maxLength)

        for (length in minLength..maxLength) {
            for ((candidate, frequency) in wordsByLength[length].orEmpty()) {
                if (candidate == normalizedWord) continue
                val distance = workspace.distance(normalizedWord, candidate, maxEditDistance)
                if (distance != null && distance > 0) {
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

    /**
     * Reusable, banded optimal-string-alignment workspace.
     *
     * Only cells within [maxDistance] of the diagonal can be part of a result
     * within the requested edit distance. Cells outside that band are treated
     * as infinity. The three rows rotate between candidates, avoiding per-row
     * allocation inside the dictionary scan.
     */
    private class OsaWorkspace(maxLength: Int) {
        private var previousPrevious = IntArray(maxLength + 1)
        private var previous = IntArray(maxLength + 1)
        private var current = IntArray(maxLength + 1)

        fun distance(left: String, right: String, maxDistance: Int): Int? {
            val leftLength = left.length
            val rightLength = right.length
            if (kotlin.math.abs(leftLength - rightLength) > maxDistance) return null

            val infinity = maxDistance + 1
            java.util.Arrays.fill(previousPrevious, 0, rightLength + 1, infinity)
            java.util.Arrays.fill(previous, 0, rightLength + 1, infinity)
            for (j in 0..minOf(rightLength, maxDistance)) {
                previous[j] = j
            }

            for (i in 1..leftLength) {
                val lower = (i - maxDistance).coerceAtLeast(1)
                val upper = (i + maxDistance).coerceAtMost(rightLength)

                current[0] = if (i <= maxDistance) i else infinity
                if (lower > 1) {
                    current[lower - 1] = infinity
                }

                for (j in lower..upper) {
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

                if (upper < rightLength) {
                    current[upper + 1] = infinity
                }

                val recycled = previousPrevious
                previousPrevious = previous
                previous = current
                current = recycled
            }

            return previous[rightLength].takeIf { it <= maxDistance }
        }
    }
}
