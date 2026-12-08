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

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** What the session needs from the keyboard and the text field it types into. */
interface TranslatorHost {
    /** Why the translator must not open in the current field (password, incognito, ...), or null if it may. */
    fun blockedReason(): String?

    /** Language code (see [TranslationLanguages]) of the active keyboard layout, if known. */
    fun keyboardLanguage(): String?

    /** Currently selected text in the field, if any. */
    fun selectedText(): String?

    /** False in editors that cannot show underlined (composing) text. */
    fun supportsPreview(): Boolean

    /** Shows [text] as underlined, replaceable text at the cursor (or over the selection). */
    fun showPreview(text: String)

    /** Keeps the previewed text and ends the underline. */
    fun finishPreview()

    /** Removes the preview. [restore] is the text the preview replaced (a selection) and is put back. */
    fun clearPreview(restore: String?)

    /** Inserts final text at the cursor. */
    fun commitText(text: String)

    fun toast(text: String)
}

/** Persistent choices of the translator. Reads are cheap; writes are fire-and-forget. */
interface TranslatorSettings {
    val enabled: Boolean
    val live: Boolean
    val favorites: List<String>
    var source: String
    var target: String
    val provider: String // auto | google | mymemory
    var noticeShown: Boolean
}

/**
 * The translate bar's brain. Typing is redirected here while the bar is open; the translation of the
 * typed text is previewed in the real field and becomes final text on Enter. All public functions
 * must be called on the main thread; network work runs on [Dispatchers.IO].
 */
class TranslatorSession(
    private val scope: CoroutineScope,
    private val host: TranslatorHost,
    private val settings: TranslatorSettings,
    private val transport: HttpTransport = UrlConnectionTransport(),
) {
    enum class Status { IDLE, WAITING, OFFLINE, FAILED }

    data class State(
        val active: Boolean = false,
        val source: String = TranslationLanguages.DEFAULT_SOURCE,
        val target: String = TranslationLanguages.DEFAULT_TARGET,
        val buffer: String = "",
        val translation: String = "",
        /** True when [translation] belongs to the current [buffer] and [source] -> [target]. */
        val fresh: Boolean = false,
        val status: Status = Status.IDLE,
        val live: Boolean = true,
    )

    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state.asStateFlow()
    val isActive: Boolean get() = _state.value.active

    private var job: Job? = null
    private var requestId = 0
    private var previewShown = false
    private var replacedSelection: String? = null
    private var pendingCommit = false

    // ---- opening / closing -------------------------------------------------------------------

    fun toggle() {
        if (isActive) close(commit = true) else open()
    }

    fun open() {
        if (isActive) return
        if (!settings.enabled) {
            host.toast("Переводчик выключен в настройках")
            return
        }
        host.blockedReason()?.let { host.toast(it); return }
        if (!settings.noticeShown) {
            settings.noticeShown = true
            host.toast(
                "Переводчик отправляет набранный в нём текст в Google Translate " +
                    "(запасной — MyMemory). Только пока открыта эта панель.",
            )
        }
        val favorites = settings.favorites
        val (source, target) = TranslatorLogic.pairOnOpen(
            favorites = favorites,
            keyboardLanguage = host.keyboardLanguage(),
            lastSource = settings.source,
            lastTarget = settings.target,
        )
        persistPair(source, target)
        val selection = host.selectedText()?.takeIf { it.isNotBlank() && it.length <= MAX_PREFILL }
        replacedSelection = selection
        previewShown = false
        pendingCommit = false
        _state.value = State(
            active = true,
            source = source,
            target = target,
            buffer = selection.orEmpty(),
            live = settings.live,
        )
        if (selection != null && settings.live) schedule(0)
    }

    /** Leaves the bar. With [commit] the previewed translation stays in the field, otherwise it is removed. */
    fun close(commit: Boolean) {
        if (!isActive) return
        cancelJob()
        if (previewShown) {
            if (commit) host.finishPreview() else host.clearPreview(replacedSelection)
        }
        resetInactive()
    }

    /** X button: throw away the typed text and the preview, stay in the bar. */
    fun clear() {
        if (!isActive) return
        cancelJob()
        if (previewShown) host.clearPreview(replacedSelection)
        previewShown = false
        replacedSelection = null
        pendingCommit = false
        _state.value = _state.value.copy(buffer = "", translation = "", fresh = false, status = Status.IDLE)
    }

    /** The editor went away (new field, keyboard hidden): drop everything without touching the field. */
    fun onEditorGone() {
        if (!isActive && !previewShown) return
        cancelJob()
        resetInactive()
    }

    private fun resetInactive() {
        previewShown = false
        replacedSelection = null
        pendingCommit = false
        _state.value = State(source = _state.value.source, target = _state.value.target)
    }

    // ---- typing ------------------------------------------------------------------------------

    fun type(text: String) {
        if (!isActive || text.isEmpty()) return
        changeBuffer(_state.value.buffer + text)
    }

    /** Returns false when there is nothing to delete, so the key can act on the field itself. */
    fun backspace(): Boolean {
        val s = _state.value
        if (!s.active) return false
        if (s.buffer.isEmpty()) return false
        changeBuffer(TranslatorLogic.deleteLastChar(s.buffer))
        return true
    }

    fun deleteWord(): Boolean {
        val s = _state.value
        if (!s.active) return false
        if (s.buffer.isEmpty()) return false
        changeBuffer(TranslatorLogic.deleteLastWord(s.buffer))
        return true
    }

    /**
     * Enter: put the translation into the field. Returns false for an empty bar, so Enter keeps its
     * normal job (send / new line) once everything is committed.
     */
    fun enter(): Boolean {
        val s = _state.value
        if (!s.active || TranslatorLogic.isBlank(s.buffer)) return false
        if (s.fresh) {
            commit()
        } else {
            // Not translated yet (still typing, failed, or live mode is off): translate now, commit on arrival.
            pendingCommit = true
            schedule(0)
        }
        return true
    }

    /** Bar button: translate right now (needed when "translate while typing" is off). */
    fun translateNow() {
        val s = _state.value
        if (!s.active || TranslatorLogic.isBlank(s.buffer)) return
        schedule(0)
    }

    private fun changeBuffer(buffer: String) {
        val s = _state.value
        cancelJob()
        pendingCommit = false
        if (TranslatorLogic.isBlank(buffer)) {
            if (previewShown) host.clearPreview(replacedSelection)
            previewShown = false
            replacedSelection = null
            _state.value = s.copy(buffer = buffer, translation = "", fresh = false, status = Status.IDLE)
            return
        }
        _state.value = s.copy(buffer = buffer, fresh = false, status = if (s.live) Status.WAITING else Status.IDLE)
        if (s.live) schedule(if (TranslatorLogic.endsAtBoundary(buffer)) BOUNDARY_DELAY_MS else TYPING_DELAY_MS)
    }

    // ---- languages ---------------------------------------------------------------------------

    fun cycleSource() {
        val s = _state.value
        if (!s.active) return
        setPair(TranslatorLogic.nextLanguage(settings.favorites, s.source, s.target), s.target)
    }

    fun cycleTarget() {
        val s = _state.value
        if (!s.active) return
        setPair(s.source, TranslatorLogic.nextLanguage(settings.favorites, s.target, s.source))
    }

    fun swap() {
        val s = _state.value
        if (!s.active) return
        setPair(s.target, s.source)
    }

    private fun setPair(source: String, target: String) {
        val s = _state.value
        persistPair(source, target)
        cancelJob()
        pendingCommit = false
        val hasText = !TranslatorLogic.isBlank(s.buffer)
        _state.value = s.copy(
            source = source, target = target, fresh = false,
            status = if (hasText && s.live) Status.WAITING else Status.IDLE,
        )
        if (hasText && s.live) schedule(0)
    }

    private fun persistPair(source: String, target: String) {
        if (settings.source != source) settings.source = source
        if (settings.target != target) settings.target = target
    }

    // ---- translating -------------------------------------------------------------------------

    private fun schedule(delayMs: Long) {
        cancelJob()
        val id = ++requestId
        val s = _state.value
        val text = s.buffer
        val from = TranslationLanguages.get(s.source)
        val to = TranslationLanguages.get(s.target)
        val service = TranslationService(providers())
        _state.value = s.copy(status = Status.WAITING)
        job = scope.launch {
            if (delayMs > 0) delay(delayMs)
            val outcome = withContext(Dispatchers.IO) {
                try {
                    Result.success(service.translate(text, from, to))
                } catch (e: TranslationException) {
                    Result.failure(e)
                }
            }
            withContext(Dispatchers.Main.immediate) {
                if (id == requestId) onResult(text, outcome)
            }
        }
    }

    private fun onResult(forBuffer: String, outcome: Result<TranslationResult>) {
        val s = _state.value
        if (!s.active || s.buffer != forBuffer) return
        val result = outcome.getOrNull()
        if (result == null) {
            pendingCommit = false
            val offline = (outcome.exceptionOrNull() as? TranslationException)?.offline == true
            _state.value = s.copy(status = if (offline) Status.OFFLINE else Status.FAILED)
            return
        }
        _state.value = s.copy(translation = result.text, fresh = true, status = Status.IDLE)
        if (host.supportsPreview()) {
            host.showPreview(result.text)
            previewShown = true
        }
        if (pendingCommit) {
            pendingCommit = false
            commit()
        }
    }

    private fun commit() {
        val s = _state.value
        if (!s.fresh || s.translation.isEmpty()) return
        if (previewShown) {
            host.finishPreview()
        } else {
            host.commitText(s.translation)
        }
        // A space after the phrase, so the next one (or normal typing) continues naturally.
        host.commitText(" ")
        previewShown = false
        replacedSelection = null
        _state.value = s.copy(buffer = "", translation = "", fresh = false, status = Status.IDLE)
    }

    private fun providers(): List<TranslationProvider> {
        val google = GoogleTranslateProvider(transport)
        val myMemory = MyMemoryProvider(transport)
        return when (settings.provider) {
            "google" -> listOf(google)
            "mymemory" -> listOf(myMemory)
            else -> listOf(google, myMemory)
        }
    }

    private fun cancelJob() {
        job?.cancel()
        job = null
        requestId++
    }

    private companion object {
        const val TYPING_DELAY_MS = 550L
        const val BOUNDARY_DELAY_MS = 120L
        const val MAX_PREFILL = 2_000
    }
}
