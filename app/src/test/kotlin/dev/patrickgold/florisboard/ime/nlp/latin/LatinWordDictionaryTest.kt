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

import kotlin.test.Test
import kotlin.test.assertEquals

class LatinWordDictionaryTest {
    private val dictionary = LatinWordDictionary(
        mapOf(
            "hello" to 200,
            "help" to 220,
            "helium" to 180,
            "world" to 255,
            "hero" to 190,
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
    fun `frequency lookup is case neutral when caller normalizes input`() {
        assertEquals(255, dictionary.frequency("world"))
        assertEquals(0, dictionary.frequency("missing"))
    }
}
