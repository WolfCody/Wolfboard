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

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SmartbarModePolicyTest {
    private fun input(
        hasSelection: Boolean = false,
        supportsSuggestions: Boolean = true,
        suggestionsEnabled: Boolean = true,
        hasComposingWord: Boolean = false,
        hasClipboardSuggestion: Boolean = false,
        hasInlineSuggestions: Boolean = false,
    ) = SmartbarModeInput(
        hasSelection = hasSelection,
        supportsSuggestions = supportsSuggestions,
        suggestionsEnabled = suggestionsEnabled,
        hasComposingWord = hasComposingWord,
        hasClipboardSuggestion = hasClipboardSuggestion,
        hasInlineSuggestions = hasInlineSuggestions,
    )

    @Test
    fun `active composing word shows candidates`() {
        assertEquals(
            SmartbarModeSituation.CURRENT_WORD,
            SmartbarModePolicy.resolve(input(hasComposingWord = true)),
        )
    }

    @Test
    fun `current word keeps candidates row collapsed to the left mode`() {
        assertFalse(SmartbarModePolicy.shouldExpand(SmartbarModeSituation.CURRENT_WORD))
    }

    @Test
    fun `empty editor shows toolbar`() {
        assertEquals(
            SmartbarModeSituation.EMPTY,
            SmartbarModePolicy.resolve(input()),
        )
        assertTrue(SmartbarModePolicy.shouldExpand(SmartbarModeSituation.EMPTY))
    }

    @Test
    fun `selection shows toolbar even when word suggestions exist`() {
        assertEquals(
            SmartbarModeSituation.SELECTION,
            SmartbarModePolicy.resolve(input(hasSelection = true, hasComposingWord = true)),
        )
    }

    @Test
    fun `selection takes precedence over clipboard chip`() {
        assertEquals(
            SmartbarModeSituation.SELECTION,
            SmartbarModePolicy.resolve(input(hasSelection = true, hasClipboardSuggestion = true)),
        )
    }

    @Test
    fun `unsupported input fields show toolbar`() {
        assertEquals(
            SmartbarModeSituation.UNSUPPORTED_FIELD,
            SmartbarModePolicy.resolve(input(supportsSuggestions = false, hasComposingWord = true)),
        )
        assertTrue(SmartbarModePolicy.shouldExpand(SmartbarModeSituation.UNSUPPORTED_FIELD))
    }

    @Test
    fun `disabled suggestions show toolbar when there is no clipboard chip`() {
        assertEquals(
            SmartbarModeSituation.EMPTY,
            SmartbarModePolicy.resolve(input(suggestionsEnabled = false, hasComposingWord = true)),
        )
    }

    @Test
    fun `fresh clipboard chip keeps candidates visible in an empty editor`() {
        assertEquals(
            SmartbarModeSituation.CLIPBOARD_ONLY,
            SmartbarModePolicy.resolve(input(hasClipboardSuggestion = true)),
        )
        assertFalse(SmartbarModePolicy.shouldExpand(SmartbarModeSituation.CLIPBOARD_ONLY))
    }

    @Test
    fun `fresh clipboard chip is independent from word suggestion switch`() {
        assertEquals(
            SmartbarModeSituation.CLIPBOARD_ONLY,
            SmartbarModePolicy.resolve(input(suggestionsEnabled = false, hasClipboardSuggestion = true)),
        )
    }

    @Test
    fun `inline suggestions keep candidates mode when suggestions are enabled`() {
        assertEquals(
            SmartbarModeSituation.INLINE_SUGGESTIONS,
            SmartbarModePolicy.resolve(input(hasInlineSuggestions = true)),
        )
        assertFalse(SmartbarModePolicy.shouldExpand(SmartbarModeSituation.INLINE_SUGGESTIONS))
    }

    @Test
    fun `disabled suggestions suppress inline suggestions mode`() {
        assertEquals(
            SmartbarModeSituation.EMPTY,
            SmartbarModePolicy.resolve(input(suggestionsEnabled = false, hasInlineSuggestions = true)),
        )
    }

    @Test
    fun `selection always wins over inline suggestions`() {
        assertEquals(
            SmartbarModeSituation.SELECTION,
            SmartbarModePolicy.resolve(input(hasSelection = true, hasInlineSuggestions = true)),
        )
    }
}
