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

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LatinWordDictionaryTest {
    private val dictionary = LatinWordDictionary(
        mapOf(
            "hello" to 200,
            "help" to 220,
            "helium" to 180,
            "world" to 255,
            "hero" to 190,
            "there" to 230,
            "their" to 210,
        ),
    )

    @Test
    fun `returns prefix matches ordered by frequency`() {
        assertEquals(
            listOf("help", "hello", "helium"),
            dictionary.suggest("hel", 3).map { it.first },
        )
    }

    @Test
    fun `does not return the exact word being typed`() {
        assertEquals(listOf("hello"), dictionary.suggest("hell", 5).map { it.first })
    }

    @Test
    fun `returns empty list for blank prefix or zero limit`() {
        assertEquals(emptyList(), dictionary.suggest("", 3))
        assertEquals(emptyList(), dictionary.suggest("he", 0))
    }

    @Test
    fun `contains exact words without case sensitivity`() {
        assertTrue(dictionary.contains("HELLO"))
        assertFalse(dictionary.contains("helloo"))
    }

    @Test
    fun `ranks spelling corrections by edit distance before frequency`() {
        assertEquals(
            listOf("there", "their"),
            dictionary.suggestCorrections("ther", limit = 2, maxEditDistance = 1).map { it.word },
        )
    }

    @Test
    fun `detects adjacent key transpositions`() {
        assertEquals(
            listOf("hello"),
            dictionary.suggestCorrections("hlelo", limit = 3, maxEditDistance = 1).map { it.word },
        )
    }

    @Test
    fun `does not suggest corrections outside the edit distance`() {
        assertEquals(
            emptyList(),
            dictionary.suggestCorrections("zzzz", limit = 3, maxEditDistance = 1),
        )
    }

    @Test
    fun `returns empty corrections for zero limit or distance`() {
        assertEquals(emptyList(), dictionary.suggestCorrections("hellp", 0, 1))
        assertEquals(emptyList(), dictionary.suggestCorrections("hellp", 3, 0))
    }

    @Test
    fun `frequency lookup returns zero for missing entries`() {
        assertEquals(255, dictionary.frequency("world"))
        assertEquals(0, dictionary.frequency("missing"))
    }

    @Test
    fun `banded OSA returns the same bounded distances as the full reference matrix`() {
        val words = buildList {
            for (length in 1..4) {
                for (mask in 0 until (1 shl length)) {
                    add(buildString {
                        for (bit in 0 until length) {
                            append(if ((mask and (1 shl bit)) == 0) 'a' else 'b')
                        }
                    })
                }
            }
        }
        val testDictionary = LatinWordDictionary(words.associateWith { 100 })

        for (source in words) {
            for (maxDistance in 1..2) {
                val expected = buildMap<String, Int> {
                    for (candidate in words) {
                        if (candidate == source) continue
                        val distance = referenceOsaDistance(source, candidate)
                        if (distance in 1..maxDistance) put(candidate, distance)
                    }
                }
                val actual = testDictionary.suggestCorrections(
                    word = source,
                    limit = words.size,
                    maxEditDistance = maxDistance,
                ).associate { it.word to it.distance }

                assertEquals(expected, actual, "source=$source, maxDistance=$maxDistance")
            }
        }
    }

    private fun referenceOsaDistance(left: String, right: String): Int {
        val matrix = Array(left.length + 1) { IntArray(right.length + 1) }
        for (i in 0..left.length) matrix[i][0] = i
        for (j in 0..right.length) matrix[0][j] = j

        for (i in 1..left.length) {
            for (j in 1..right.length) {
                val substitutionCost = if (left[i - 1] == right[j - 1]) 0 else 1
                var distance = minOf(
                    matrix[i - 1][j] + 1,
                    matrix[i][j - 1] + 1,
                    matrix[i - 1][j - 1] + substitutionCost,
                )
                if (
                    i > 1 && j > 1 &&
                    left[i - 1] == right[j - 2] &&
                    left[i - 2] == right[j - 1]
                ) {
                    distance = minOf(distance, matrix[i - 2][j - 2] + 1)
                }
                matrix[i][j] = distance
            }
        }
        return matrix[left.length][right.length]
    }


    @Test
    fun `bounded prefix selection matches full ranking for several prefixes and limits`() {
        val words = mapOf(
            "al" to 255,
            "all" to 40,
            "also" to 255,
            "alter" to 255,
            "albatross" to 50,
            "algebra" to 50,
            "alpha" to 10,
            "alps" to 10,
            "beta" to 255,
            "better" to 90,
            "zebra" to 200,
        )
        val testDictionary = LatinWordDictionary(words)

        for (prefix in listOf("a", "al", "alp", "b", "z", "missing")) {
            for (limit in listOf(1, 2, 4, 8)) {
                val expected = words.entries
                    .filter { (word, _) -> word.startsWith(prefix) && word != prefix }
                    .sortedWith(
                        compareByDescending<Map.Entry<String, Int>> { it.value }
                            .thenBy { it.key.length }
                            .thenBy { it.key },
                    )
                    .take(limit)
                    .map { it.key }

                assertEquals(expected, testDictionary.suggest(prefix, limit).map { it.first },
                    "prefix=$prefix, limit=$limit")
            }
        }
    }

    @Test
    fun `bounded prefix selection excludes the exact typed word`() {
        val testDictionary = LatinWordDictionary(
            mapOf("a" to 255, "able" to 100, "about" to 200),
        )
        assertEquals(listOf("about", "able"), testDictionary.suggest("a", 5).map { it.first })
    }

}
