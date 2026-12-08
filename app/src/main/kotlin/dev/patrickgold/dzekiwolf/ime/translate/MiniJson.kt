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
 * A tiny JSON reader (objects -> Map, arrays -> List, numbers -> Double, strings, booleans, null).
 * The translation services answer with small documents, so a 80-line parser keeps the keyboard free
 * of extra dependencies and lets the answer parsing run in plain JVM unit tests.
 */
internal object MiniJson {
    class ParseException(message: String) : Exception(message)

    fun parse(text: String): Any? {
        val p = Parser(text)
        p.skipWs()
        val value = p.readValue()
        p.skipWs()
        if (p.pos != text.length) throw ParseException("trailing data at ${p.pos}")
        return value
    }

    private class Parser(val s: String) {
        var pos = 0

        fun skipWs() {
            while (pos < s.length && s[pos].isWhitespace()) pos++
        }

        fun readValue(): Any? {
            if (pos >= s.length) throw ParseException("unexpected end")
            return when (val c = s[pos]) {
                '{' -> readObject()
                '[' -> readArray()
                '"' -> readString()
                't' -> literal("true", true)
                'f' -> literal("false", false)
                'n' -> literal("null", null)
                else -> if (c == '-' || c.isDigit()) readNumber() else throw ParseException("bad char '$c' at $pos")
            }
        }

        private fun literal(word: String, value: Any?): Any? {
            if (!s.startsWith(word, pos)) throw ParseException("bad literal at $pos")
            pos += word.length
            return value
        }

        private fun readNumber(): Double {
            val start = pos
            while (pos < s.length && (s[pos].isDigit() || s[pos] in "+-.eE")) pos++
            return s.substring(start, pos).toDoubleOrNull() ?: throw ParseException("bad number at $start")
        }

        private fun readString(): String {
            pos++ // opening quote
            val sb = StringBuilder()
            while (true) {
                if (pos >= s.length) throw ParseException("unterminated string")
                val c = s[pos++]
                when (c) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        if (pos >= s.length) throw ParseException("bad escape")
                        when (val e = s[pos++]) {
                            '"', '\\', '/' -> sb.append(e)
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                if (pos + 4 > s.length) throw ParseException("bad unicode escape")
                                val code = s.substring(pos, pos + 4).toIntOrNull(16)
                                    ?: throw ParseException("bad unicode escape")
                                sb.append(code.toChar())
                                pos += 4
                            }
                            else -> throw ParseException("bad escape '\\$e'")
                        }
                    }
                    else -> sb.append(c)
                }
            }
        }

        private fun readArray(): List<Any?> {
            pos++
            val list = ArrayList<Any?>()
            skipWs()
            if (pos < s.length && s[pos] == ']') { pos++; return list }
            while (true) {
                skipWs()
                list += readValue()
                skipWs()
                if (pos >= s.length) throw ParseException("unterminated array")
                when (s[pos++]) {
                    ',' -> continue
                    ']' -> return list
                    else -> throw ParseException("bad array at ${pos - 1}")
                }
            }
        }

        private fun readObject(): Map<String, Any?> {
            pos++
            val map = LinkedHashMap<String, Any?>()
            skipWs()
            if (pos < s.length && s[pos] == '}') { pos++; return map }
            while (true) {
                skipWs()
                if (pos >= s.length || s[pos] != '"') throw ParseException("object key expected at $pos")
                val key = readString()
                skipWs()
                if (pos >= s.length || s[pos++] != ':') throw ParseException("':' expected")
                skipWs()
                map[key] = readValue()
                skipWs()
                if (pos >= s.length) throw ParseException("unterminated object")
                when (s[pos++]) {
                    ',' -> continue
                    '}' -> return map
                    else -> throw ParseException("bad object at ${pos - 1}")
                }
            }
        }
    }
}
