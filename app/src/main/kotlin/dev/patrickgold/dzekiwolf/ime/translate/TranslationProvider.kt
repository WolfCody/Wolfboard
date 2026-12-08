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
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.net.UnknownHostException

/** Raised by a provider when it could not produce a translation. */
class TranslationException(message: String, val offline: Boolean = false, cause: Throwable? = null) :
    Exception(message, cause)

/** The only place that touches the network. Tests replace it with a fake. */
fun interface HttpTransport {
    @Throws(IOException::class)
    fun get(url: String): String
}

/**
 * Plain `HttpURLConnection`, https only, short timeouts, no cookies, nothing is logged.
 * Called from a background dispatcher only.
 */
class UrlConnectionTransport(
    private val connectTimeoutMs: Int = 3_000,
    private val readTimeoutMs: Int = 6_000,
) : HttpTransport {
    override fun get(url: String): String {
        require(url.startsWith("https://")) { "https only" }
        val connection = URL(url).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = connectTimeoutMs
            connection.readTimeout = readTimeoutMs
            connection.useCaches = false
            connection.instanceFollowRedirects = false
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Android) WolfBoard")
            val code = connection.responseCode
            if (code !in 200..299) throw IOException("HTTP $code")
            return connection.inputStream.use { it.readBytes().toString(Charsets.UTF_8) }
        } finally {
            connection.disconnect()
        }
    }
}

interface TranslationProvider {
    val id: String

    /** Largest piece (UTF-8 bytes) the service accepts per request. */
    val maxChunkBytes: Int

    /** Translates one piece of text. Blocking, call off the main thread. */
    @Throws(TranslationException::class)
    fun translate(text: String, from: TranslationLanguage, to: TranslationLanguage): String
}

private fun enc(text: String): String = URLEncoder.encode(text, "UTF-8")

private fun IOException.toTranslationException(): TranslationException = TranslationException(
    message = message ?: "network error",
    offline = this is UnknownHostException || this is java.net.ConnectException || this is java.net.SocketTimeoutException,
    cause = this,
)

/** The key-less endpoint behind Google Translate. Best quality, unofficial, may change or throttle. */
class GoogleTranslateProvider(private val transport: HttpTransport) : TranslationProvider {
    override val id = "google"
    override val maxChunkBytes = 1_200

    override fun translate(text: String, from: TranslationLanguage, to: TranslationLanguage): String {
        val url = "https://translate.googleapis.com/translate_a/single?client=gtx" +
            "&sl=${enc(from.googleCode)}&tl=${enc(to.googleCode)}&dt=t&q=${enc(text)}"
        val body = try {
            transport.get(url)
        } catch (e: IOException) {
            throw e.toTranslationException()
        }
        return parse(body)
    }

    companion object {
        /** Answer shape: `[[[\"translated\",\"original\",...],[\"next piece\",\"next original\",...]],null,\"ru\"]`. */
        fun parse(body: String): String {
            val root = try {
                MiniJson.parse(body)
            } catch (e: MiniJson.ParseException) {
                throw TranslationException("bad answer: ${e.message}", cause = e)
            }
            val segments = ((root as? List<*>)?.firstOrNull() as? List<*>)
                ?: throw TranslationException("unexpected answer")
            val out = StringBuilder()
            for (segment in segments) {
                val piece = (segment as? List<*>)?.firstOrNull() as? String ?: continue
                out.append(piece)
            }
            if (out.isEmpty()) throw TranslationException("empty answer")
            return out.toString()
        }
    }
}

/** Official free API of MyMemory. Small limit per request and per day, used as the fallback. */
class MyMemoryProvider(private val transport: HttpTransport) : TranslationProvider {
    override val id = "mymemory"
    override val maxChunkBytes = 450

    override fun translate(text: String, from: TranslationLanguage, to: TranslationLanguage): String {
        val url = "https://api.mymemory.translated.net/get?q=${enc(text)}" +
            "&langpair=${enc(from.myMemoryCode)}%7C${enc(to.myMemoryCode)}"
        val body = try {
            transport.get(url)
        } catch (e: IOException) {
            throw e.toTranslationException()
        }
        return parse(body)
    }

    companion object {
        fun parse(body: String): String {
            val root = try {
                MiniJson.parse(body)
            } catch (e: MiniJson.ParseException) {
                throw TranslationException("bad answer: ${e.message}", cause = e)
            } as? Map<*, *> ?: throw TranslationException("unexpected answer")
            val status = when (val s = root["responseStatus"]) {
                is Double -> s.toInt()
                is String -> s.toIntOrNull() ?: 0
                else -> 200
            }
            if (status != 200) throw TranslationException("MyMemory status $status")
            val text = (root["responseData"] as? Map<*, *>)?.get("translatedText") as? String
                ?: throw TranslationException("unexpected answer")
            if (text.startsWith("MYMEMORY WARNING")) throw TranslationException("MyMemory daily limit")
            return TranslatorLogic.decodeEntities(text)
        }
    }
}

data class TranslationResult(val text: String, val providerId: String)

/**
 * Tries the providers in order; the first that answers wins. Long text is cut into sentence-sized
 * pieces per provider, each piece keeps its own leading and trailing whitespace.
 */
class TranslationService(private val providers: List<TranslationProvider>) {

    @Throws(TranslationException::class)
    fun translate(text: String, from: TranslationLanguage, to: TranslationLanguage): TranslationResult {
        if (text.isBlank()) return TranslationResult(text, "none")
        if (from.code == to.code) return TranslationResult(text, "none")
        var last: TranslationException? = null
        var offlineCount = 0
        for (provider in providers) {
            try {
                return TranslationResult(translateWith(provider, text, from, to), provider.id)
            } catch (e: TranslationException) {
                last = e
                if (e.offline) offlineCount++
            }
        }
        throw TranslationException(
            message = last?.message ?: "no provider",
            offline = providers.isNotEmpty() && offlineCount == providers.size,
            cause = last,
        )
    }

    private fun translateWith(
        provider: TranslationProvider,
        text: String,
        from: TranslationLanguage,
        to: TranslationLanguage,
    ): String {
        val out = StringBuilder()
        for (piece in TranslatorLogic.split(text, provider.maxChunkBytes)) {
            val (lead, body, trail) = TranslatorLogic.splitWhitespace(piece)
            out.append(lead)
            if (body.isNotEmpty()) out.append(provider.translate(body, from, to))
            out.append(trail)
        }
        return out.toString()
    }
}
