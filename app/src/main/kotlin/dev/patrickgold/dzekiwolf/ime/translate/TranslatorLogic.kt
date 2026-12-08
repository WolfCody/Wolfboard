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
 * Pure text / language rules of the translate bar. No Android, no coroutines, so every rule can be
 * unit tested on a plain JVM.
 */
object TranslatorLogic {

    /** Removes the last user-visible character (a surrogate pair or base + combining marks count as one). */
    fun deleteLastChar(text: String): String {
        if (text.isEmpty()) return text
        var end = text.length
        // Drop trailing combining marks / variation selectors together with their base char.
        while (end > 0) {
            val cp = text.codePointBefore(end)
            end -= Character.charCount(cp)
            if (!isCombining(cp)) break
        }
        return text.substring(0, end)
    }

    private fun isCombining(cp: Int): Boolean {
        return when (Character.getType(cp)) {
            Character.NON_SPACING_MARK.toInt(),
            Character.ENCLOSING_MARK.toInt(),
            Character.COMBINING_SPACING_MARK.toInt() -> true
            else -> cp == 0x200D || cp in 0xFE00..0xFE0F
        }
    }

    /** Removes the trailing whitespace and then the last word. */
    fun deleteLastWord(text: String): String {
        var end = text.length
        while (end > 0 && text[end - 1].isWhitespace()) end--
        while (end > 0 && !text[end - 1].isWhitespace()) end--
        return text.substring(0, end)
    }

    fun isBlank(text: String): Boolean = text.isBlank()

    /** True when the text just got a boundary (space, newline, sentence end) so it is worth translating right away. */
    fun endsAtBoundary(text: String): Boolean {
        val last = text.lastOrNull() ?: return false
        return last.isWhitespace() || last in ".,!?;:…。！？"
    }

    /** Next favorite after [current] that is not [other]; wraps around. Never returns [other]. */
    fun nextLanguage(favorites: List<String>, current: String, other: String): String {
        val pool = favorites.filter { it != other }
        if (pool.isEmpty()) return current
        val index = pool.indexOf(current)
        return pool[(index + 1).mod(pool.size)]
    }

    /**
     * Source/target when the bar opens. The keyboard language wins as source when it is one of the
     * favorites; the target stays the last one used unless it would equal the source.
     */
    fun pairOnOpen(
        favorites: List<String>,
        keyboardLanguage: String?,
        lastSource: String,
        lastTarget: String,
    ): Pair<String, String> {
        val source = when {
            keyboardLanguage != null && keyboardLanguage in favorites -> keyboardLanguage
            lastSource in favorites -> lastSource
            else -> favorites.first()
        }
        val target = when {
            lastTarget != source && lastTarget in favorites -> lastTarget
            lastSource != source && lastSource in favorites -> lastSource
            else -> favorites.first { it != source }
        }
        return source to target
    }

    /** Splits [text] into pieces of at most [maxBytes] UTF-8 bytes each; joining the pieces gives back [text] exactly. */
    fun split(text: String, maxBytes: Int): List<String> {
        require(maxBytes >= 8)
        if (utf8Size(text) <= maxBytes) return listOf(text)
        val result = ArrayList<String>()
        val current = StringBuilder()
        var currentBytes = 0
        for (sentence in sentences(text)) {
            val size = utf8Size(sentence)
            if (size > maxBytes) {
                if (current.isNotEmpty()) {
                    result += current.toString(); current.setLength(0); currentBytes = 0
                }
                result += hardSplit(sentence, maxBytes)
            } else if (currentBytes + size > maxBytes) {
                result += current.toString()
                current.setLength(0); current.append(sentence); currentBytes = size
            } else {
                current.append(sentence); currentBytes += size
            }
        }
        if (current.isNotEmpty()) result += current.toString()
        return result
    }

    /** Sentences keep their trailing punctuation and whitespace, so nothing is lost. */
    private fun sentences(text: String): List<String> {
        val out = ArrayList<String>()
        val sb = StringBuilder()
        var i = 0
        while (i < text.length) {
            val c = text[i]
            sb.append(c)
            i++
            if (c in ".!?…。！？\n") {
                while (i < text.length && (text[i].isWhitespace() || text[i] in ".!?…")) {
                    sb.append(text[i]); i++
                }
                out += sb.toString(); sb.setLength(0)
            }
        }
        if (sb.isNotEmpty()) out += sb.toString()
        return out
    }

    /** Splits an overlong sentence at spaces, and as a last resort inside a word, on code point boundaries. */
    private fun hardSplit(text: String, maxBytes: Int): List<String> {
        val out = ArrayList<String>()
        val sb = StringBuilder()
        var bytes = 0
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val chars = Character.charCount(cp)
            val size = utf8Size(cp)
            if (bytes + size > maxBytes) {
                // prefer to cut after the last space in the piece
                val cut = sb.lastIndexOf(" ")
                if (cut > 0 && cut < sb.length - 1) {
                    out += sb.substring(0, cut + 1)
                    val rest = sb.substring(cut + 1)
                    sb.setLength(0); sb.append(rest); bytes = utf8Size(rest)
                } else {
                    out += sb.toString(); sb.setLength(0); bytes = 0
                }
            }
            sb.appendCodePoint(cp); bytes += size
            i += chars
        }
        if (sb.isNotEmpty()) out += sb.toString()
        return out
    }

    fun utf8Size(text: String): Int {
        var n = 0
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            n += utf8Size(cp)
            i += Character.charCount(cp)
        }
        return n
    }

    private fun utf8Size(cp: Int): Int = when {
        cp < 0x80 -> 1
        cp < 0x800 -> 2
        cp < 0x10000 -> 3
        else -> 4
    }

    /** Splits a piece into (leading whitespace, body, trailing whitespace); services trim, we restore. */
    fun splitWhitespace(piece: String): Triple<String, String, String> {
        val lead = piece.takeWhile { it.isWhitespace() }
        if (lead.length == piece.length) return Triple(lead, "", "")
        val trail = piece.takeLastWhile { it.isWhitespace() }
        return Triple(lead, piece.substring(lead.length, piece.length - trail.length), trail)
    }

    /** Decodes the few HTML entities MyMemory leaves in its answers. */
    fun decodeEntities(text: String): String {
        if ('&' !in text) return text
        val named = mapOf("&amp;" to "&", "&lt;" to "<", "&gt;" to ">", "&quot;" to "\"", "&apos;" to "'", "&nbsp;" to " ")
        var out = text
        for ((k, v) in named) out = out.replace(k, v)
        val numeric = Regex("&#(x?)([0-9a-fA-F]+);")
        return numeric.replace(out) { m ->
            val radix = if (m.groupValues[1].isEmpty()) 10 else 16
            val cp = m.groupValues[2].toIntOrNull(radix)
            if (cp != null && cp in 1..0x10FFFF) String(Character.toChars(cp)) else m.value
        }
    }
}
