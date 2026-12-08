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

import java.io.IOException
import java.net.UnknownHostException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class TranslationProviderTest {
    private val ru = TranslationLanguages.get("ru")
    private val en = TranslationLanguages.get("en")
    private val he = TranslationLanguages.get("he")

    @Test
    fun miniJson_parsesNestedAndEscapes() {
        val v = MiniJson.parse("""{"a":[1,2.5,-3e2,true,false,null,"x\"y\n\u0416"],"b":{}}""") as Map<*, *>
        val a = v["a"] as List<*>
        assertEquals(listOf(1.0, 2.5, -300.0, true, false, null, "x\"y\nЖ"), a)
        assertEquals(emptyMap<String, Any?>(), v["b"])
        assertFailsWith<MiniJson.ParseException> { MiniJson.parse("[1,2") }
        assertFailsWith<MiniJson.ParseException> { MiniJson.parse("{\"a\" 1}") }
        assertFailsWith<MiniJson.ParseException> { MiniJson.parse("[1] x") }
    }

    @Test
    fun google_joinsSegments() {
        val body = """[[["Hello, ","Привет, ",null,null,10],["world","мир",null,null,10]],null,"ru"]"""
        assertEquals("Hello, world", GoogleTranslateProvider.parse(body))
        assertFailsWith<TranslationException> { GoogleTranslateProvider.parse("[[]]") }
        assertFailsWith<TranslationException> { GoogleTranslateProvider.parse("<html>") }
    }

    @Test
    fun google_buildsUrlWithHebrewCode() {
        var seen = ""
        val p = GoogleTranslateProvider { url -> seen = url; """[[["שלום","hello"]]]""" }
        assertEquals("שלום", p.translate("hello", en, he))
        assertTrue("tl=iw" in seen && "sl=en" in seen && "q=hello" in seen, seen)
        assertTrue(seen.startsWith("https://translate.googleapis.com/"))
    }

    @Test
    fun myMemory_parsesStatusAndEntities() {
        assertEquals("it's", MyMemoryProvider.parse("""{"responseData":{"translatedText":"it&#39;s"},"responseStatus":200}"""))
        assertEquals("ok", MyMemoryProvider.parse("""{"responseData":{"translatedText":"ok"},"responseStatus":"200"}"""))
        assertFailsWith<TranslationException> {
            MyMemoryProvider.parse("""{"responseData":{"translatedText":"x"},"responseStatus":429}""")
        }
        assertFailsWith<TranslationException> {
            MyMemoryProvider.parse("""{"responseData":{"translatedText":"MYMEMORY WARNING: YOU USED ALL"},"responseStatus":200}""")
        }
    }

    @Test
    fun service_fallsBackToSecondProvider() {
        val broken = GoogleTranslateProvider { throw IOException("HTTP 429") }
        val ok = MyMemoryProvider { """{"responseData":{"translatedText":"Hi"},"responseStatus":200}""" }
        val result = TranslationService(listOf(broken, ok)).translate("Привет", ru, en)
        assertEquals("Hi", result.text)
        assertEquals("mymemory", result.providerId)
    }

    @Test
    fun service_reportsOfflineOnlyWhenEveryProviderIsOffline() {
        val off1 = GoogleTranslateProvider { throw UnknownHostException("x") }
        val off2 = MyMemoryProvider { throw UnknownHostException("x") }
        val e = assertFailsWith<TranslationException> { TranslationService(listOf(off1, off2)).translate("a", ru, en) }
        assertTrue(e.offline)
        val mixed = MyMemoryProvider { throw IOException("HTTP 500") }
        val e2 = assertFailsWith<TranslationException> { TranslationService(listOf(off1, mixed)).translate("a", ru, en) }
        assertTrue(!e2.offline)
    }

    @Test
    fun service_keepsWhitespaceAndSplitsLongText() {
        var calls = 0
        val echo = GoogleTranslateProvider { url ->
            calls++
            val q = java.net.URLDecoder.decode(url.substringAfter("&q="), "UTF-8")
            """[[["${q.uppercase()}","${q}"]]]"""
        }
        val svc = TranslationService(listOf(echo))
        assertEquals("  HELLO \n", svc.translate("  hello \n", ru, en).text)
        val long = "Предложение номер один. ".repeat(80)
        val out = svc.translate(long, ru, en).text
        assertTrue(calls > 2)
        assertEquals(long.uppercase(), out)
    }

    @Test
    fun service_skipsBlankAndSameLanguage() {
        val never = GoogleTranslateProvider { throw IOException("must not be called") }
        val svc = TranslationService(listOf(never))
        assertEquals("   ", svc.translate("   ", ru, en).text)
        assertEquals("same", svc.translate("same", en, en).text)
    }
}
