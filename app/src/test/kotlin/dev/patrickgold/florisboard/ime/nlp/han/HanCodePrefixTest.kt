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

package dev.patrickgold.florisboard.ime.nlp.han

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class HanCodePrefixTest {
    @Test
    fun `returns the exclusive range upper bound for common Zhengma prefixes`() {
        assertEquals("b", nextCodePrefix("a"))
        assertEquals("ab{", nextCodePrefix("abz"))
        assertEquals("{", nextCodePrefix("z"))
        assertEquals("ac", nextCodePrefix("ab"))
    }

    @Test
    fun `carries across maximum code points at the end of a prefix`() {
        val maximumCodePoint = String(Character.toChars(Character.MAX_CODE_POINT))
        assertEquals("b", nextCodePrefix("a$maximumCodePoint"))
    }

    @Test
    fun `skips the UTF-16 surrogate range when computing a Unicode bound`() {
        assertEquals("\uE000", nextCodePrefix("\uD7FF"))
    }

    @Test
    fun `returns null when no exclusive upper bound exists`() {
        val maximumCodePoint = String(Character.toChars(Character.MAX_CODE_POINT))
        assertNull(nextCodePrefix(""))
        assertNull(nextCodePrefix(maximumCodePoint))
        assertNull(nextCodePrefix("\uD800"))
    }
}
