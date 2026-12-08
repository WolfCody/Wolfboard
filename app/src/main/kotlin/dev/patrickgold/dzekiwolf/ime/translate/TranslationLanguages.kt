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

/**
 * One language the translator can use. [code] is the code stored in the settings (and used as a
 * keyboard-language match); [googleCode] / [myMemoryCode] are what the two services expect.
 */
data class TranslationLanguage(
    val code: String,
    val nativeName: String,
    val russianName: String,
    val googleCode: String = code,
    val myMemoryCode: String = code,
)

object TranslationLanguages {
    val all: List<TranslationLanguage> = listOf(
        TranslationLanguage("ru", "Русский", "Русский"),
        TranslationLanguage("en", "English", "Английский"),
        TranslationLanguage("he", "עברית", "Иврит", googleCode = "iw"),
        TranslationLanguage("uk", "Українська", "Украинский"),
        TranslationLanguage("de", "Deutsch", "Немецкий"),
        TranslationLanguage("fr", "Français", "Французский"),
        TranslationLanguage("es", "Español", "Испанский"),
        TranslationLanguage("it", "Italiano", "Итальянский"),
        TranslationLanguage("pt", "Português", "Португальский"),
        TranslationLanguage("pl", "Polski", "Польский"),
        TranslationLanguage("tr", "Türkçe", "Турецкий"),
        TranslationLanguage("ar", "العربية", "Арабский"),
        TranslationLanguage("kk", "Қазақша", "Казахский"),
        TranslationLanguage("zh-CN", "中文", "Китайский"),
        TranslationLanguage("ja", "日本語", "Японский"),
        TranslationLanguage("ko", "한국어", "Корейский"),
    )

    const val DEFAULT_FAVORITES = "ru,en,he"
    const val DEFAULT_SOURCE = "ru"
    const val DEFAULT_TARGET = "en"

    private val byCode: Map<String, TranslationLanguage> = all.associateBy { it.code }

    fun find(code: String): TranslationLanguage? = byCode[code]

    /** Never null: unknown codes are shown as their upper-case code and sent to the services as is. */
    fun get(code: String): TranslationLanguage =
        byCode[code] ?: TranslationLanguage(code, code.uppercase(), code.uppercase())

    /**
     * Parses the stored comma separated list. Unknown codes and duplicates are dropped; fewer than
     * two valid languages falls back to [DEFAULT_FAVORITES] so the bar always has something to cycle.
     */
    fun parseFavorites(csv: String): List<String> {
        val parsed = csv.split(',')
            .map { it.trim() }
            .filter { it in byCode }
            .distinct()
        return if (parsed.size >= 2) parsed else DEFAULT_FAVORITES.split(',')
    }

    fun joinFavorites(codes: Collection<String>): String =
        all.map { it.code }.filter { it in codes }.joinToString(",")

    /** The two-letter language of a keyboard locale tag such as `ru-RU` or `zh-CN` -> matching code or null. */
    fun codeForKeyboardLanguage(languageTag: String): String? {
        val tag = languageTag.replace('_', '-')
        byCode[tag]?.let { return it.code }
        val base = tag.substringBefore('-').lowercase()
        val normalized = if (base == "iw") "he" else base
        return byCode[normalized]?.code
            ?: all.firstOrNull { it.code.substringBefore('-') == normalized }?.code
    }
}
