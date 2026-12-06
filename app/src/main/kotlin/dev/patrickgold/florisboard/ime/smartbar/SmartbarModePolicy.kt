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

package dev.patrickgold.florisboard.ime.smartbar

/**
 * Stable UI situations used by the automatic candidates/actions switch.
 *
 * The current word itself is deliberately not part of this enum: typing another
 * character must not reset a manual toggle while the user is still composing.
 */
internal enum class SmartbarModeSituation {
    SELECTION,
    UNSUPPORTED_FIELD,
    INLINE_SUGGESTIONS,
    CURRENT_WORD,
    CLIPBOARD_ONLY,
    EMPTY,
}

internal data class SmartbarModeInput(
    val hasSelection: Boolean,
    val supportsSuggestions: Boolean,
    val suggestionsEnabled: Boolean,
    val hasComposingWord: Boolean,
    val hasClipboardSuggestion: Boolean,
    val hasInlineSuggestions: Boolean,
)

/**
 * Pure policy for the shared Smartbar row. No Android or preference APIs are
 * used here, which keeps the switching rules straightforward to unit test.
 */
internal object SmartbarModePolicy {
    fun resolve(input: SmartbarModeInput): SmartbarModeSituation = when {
        input.hasSelection -> SmartbarModeSituation.SELECTION
        !input.supportsSuggestions -> SmartbarModeSituation.UNSUPPORTED_FIELD
        input.hasClipboardSuggestion -> SmartbarModeSituation.CLIPBOARD_ONLY
        !input.suggestionsEnabled -> SmartbarModeSituation.EMPTY
        input.hasInlineSuggestions -> SmartbarModeSituation.INLINE_SUGGESTIONS
        input.hasComposingWord -> SmartbarModeSituation.CURRENT_WORD
        else -> SmartbarModeSituation.EMPTY
    }

    /**
     * In the shared layout, expanded=true displays quick actions; false displays
     * candidates. A fresh clipboard chip is the exception to the empty-field
     * default and keeps the candidates row visible.
     */
    fun shouldExpand(situation: SmartbarModeSituation): Boolean = when (situation) {
        SmartbarModeSituation.INLINE_SUGGESTIONS,
        SmartbarModeSituation.CURRENT_WORD,
        SmartbarModeSituation.CLIPBOARD_ONLY,
        -> false

        SmartbarModeSituation.SELECTION,
        SmartbarModeSituation.UNSUPPORTED_FIELD,
        SmartbarModeSituation.EMPTY,
        -> true
    }
}


/**
 * Identity of the editor situation. The composing text itself is deliberately
 * omitted, so changing "h" to "he" does not invalidate a manual choice.
 */
internal data class SmartbarModeKey(
    val editorPackage: String?,
    val inputType: Int,
    val situation: SmartbarModeSituation,
)

/**
 * Keeps a manual shared-row choice until the editor situation changes.
 *
 * The class is intentionally free of Android and persistence APIs so that its
 * lifecycle rules can be tested independently from Compose and the IME service.
 */
internal class SmartbarModeStateMachine {
    private var lastKey: SmartbarModeKey? = null
    private var manualExpanded: Boolean? = null

    @Synchronized
    fun resolve(key: SmartbarModeKey, defaultExpanded: Boolean): Boolean {
        if (lastKey != key) {
            lastKey = key
            manualExpanded = null
        }
        return manualExpanded ?: defaultExpanded
    }

    @Synchronized
    fun setManual(key: SmartbarModeKey, expanded: Boolean) {
        if (lastKey != key) {
            lastKey = key
            manualExpanded = null
        }
        manualExpanded = expanded
    }

    @Synchronized
    fun reset() {
        lastKey = null
        manualExpanded = null
    }
}
