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

package dev.patrickgold.dzekiwolf.ime.translate

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TranslatorLogicTest {

    @Test
    fun deleteLastChar_handlesPlainSurrogateAndCombining() {
        assertEquals("приве", TranslatorLogic.deleteLastChar("привет"))
        assertEquals("ab", TranslatorLogic.deleteLastChar("ab\uD83D\uDC3A")) // wolf emoji is one char
        assertEquals("a", TranslatorLogic.deleteLastChar("ae\u0301")) // e + combining acute
        assertEquals("", TranslatorLogic.deleteLastChar(""))
    }

    @Test
    fun deleteLastWord_skipsTrailingSpaces() {
        assertEquals("hello ", TranslatorLogic.deleteLastWord("hello world"))
        assertEquals("hello ", TranslatorLogic.deleteLastWord("hello world   "))
        assertEquals("", TranslatorLogic.deleteLastWord("hello"))
        assertEquals("", TranslatorLogic.deleteLastWord("   "))
    }

    @Test
    fun boundary_detection() {
        assertTrue(TranslatorLogic.endsAtBoundary("hi "))
        assertTrue(TranslatorLogic.endsAtBoundary("hi."))
        assertFalse(TranslatorLogic.endsAtBoundary("hi"))
        assertFalse(TranslatorLogic.endsAtBoundary(""))
    }

    @Test
    fun nextLanguage_cyclesAndSkipsOther() {
        val fav = listOf("ru", "en", "he")
        assertEquals("he", TranslatorLogic.nextLanguage(fav, current = "en", other = "ru"))
        assertEquals("en", TranslatorLogic.nextLanguage(fav, current = "he", other = "ru"))
        assertEquals("en", TranslatorLogic.nextLanguage(fav, current = "ru", other = "he"))
        assertEquals("ru", TranslatorLogic.nextLanguage(fav, current = "he", other = "en"))
        // current not in the list yet -> first allowed one
        assertEquals("en", TranslatorLogic.nextLanguage(fav, current = "de", other = "ru"))
        assertEquals("en", TranslatorLogic.nextLanguage(listOf("en"), current = "en", other = "ru"))
    }

    @Test
    fun pairOnOpen_followsKeyboardLanguage() {
        val fav = listOf("ru", "en", "he")
        assertEquals("ru" to "en", TranslatorLogic.pairOnOpen(fav, "ru", "ru", "en"))
        // English keyboard: source en, target falls back to the previous source
        assertEquals("en" to "ru", TranslatorLogic.pairOnOpen(fav, "en", "ru", "en"))
        // keyboard language not a favorite: keep the last pair
        assertEquals("ru" to "he", TranslatorLogic.pairOnOpen(fav, "de", "ru", "he"))
        // no keyboard language
        assertEquals("he" to "en", TranslatorLogic.pairOnOpen(fav, null, "he", "en"))
        // stale prefs
        assertEquals("ru" to "en", TranslatorLogic.pairOnOpen(fav, null, "zz", "zz"))
    }

    @Test
    fun split_isLosslessAndRespectsLimit() {
        val sentence = "Это довольно длинное предложение для проверки. "
        val text = sentence.repeat(30) + "Хвост без точки"
        val pieces = TranslatorLogic.split(text, 450)
        assertEquals(text, pieces.joinToString(""))
        assertTrue(pieces.size > 1)
        assertTrue(pieces.all { TranslatorLogic.utf8Size(it) <= 450 })

        val oneWord = "я".repeat(700) // single "word" longer than the limit
        val hard = TranslatorLogic.split(oneWord, 100)
        assertEquals(oneWord, hard.joinToString(""))
        assertTrue(hard.all { TranslatorLogic.utf8Size(it) <= 100 })

        val longNoPunctuation = "слово ".repeat(200)
        val spaced = TranslatorLogic.split(longNoPunctuation, 120)
        assertEquals(longNoPunctuation, spaced.joinToString(""))
        assertTrue(spaced.all { TranslatorLogic.utf8Size(it) <= 120 })

        assertEquals(listOf("short"), TranslatorLogic.split("short", 450))
    }

    @Test
    fun split_doesNotCutSurrogatePairs() {
        val text = "\uD83D\uDC3A".repeat(100)
        val pieces = TranslatorLogic.split(text, 40)
        assertEquals(text, pieces.joinToString(""))
        assertTrue(pieces.all { TranslatorLogic.utf8Size(it) <= 40 })
        assertTrue(pieces.all { it.length % 2 == 0 })
    }

    @Test
    fun whitespaceSplit_roundTrips() {
        assertEquals(Triple("  ", "a b", " \n"), TranslatorLogic.splitWhitespace("  a b \n"))
        assertEquals(Triple("   ", "", ""), TranslatorLogic.splitWhitespace("   "))
    }

    @Test
    fun entities_areDecoded() {
        assertEquals("it's \"ok\" & <fine>", TranslatorLogic.decodeEntities("it&#39;s &quot;ok&quot; &amp; &lt;fine&gt;"))
        assertEquals("A", TranslatorLogic.decodeEntities("&#x41;"))
        assertEquals("plain", TranslatorLogic.decodeEntities("plain"))
    }

    @Test
    fun languages_parseAndMatchKeyboard() {
        assertEquals(listOf("ru", "en", "he"), TranslationLanguages.parseFavorites("ru, en,he,xx,ru"))
        assertEquals(listOf("ru", "en", "he"), TranslationLanguages.parseFavorites("de")) // too few -> default
        assertEquals("ru,he", TranslationLanguages.joinFavorites(setOf("he", "ru")))
        assertEquals("ru", TranslationLanguages.codeForKeyboardLanguage("ru-RU"))
        assertEquals("he", TranslationLanguages.codeForKeyboardLanguage("iw"))
        assertEquals("zh-CN", TranslationLanguages.codeForKeyboardLanguage("zh-CN"))
        assertEquals("zh-CN", TranslationLanguages.codeForKeyboardLanguage("zh_TW".replace("TW", "CN")))
        assertEquals(null, TranslationLanguages.codeForKeyboardLanguage("xx"))
        assertEquals("iw", TranslationLanguages.get("he").googleCode)
    }
}
