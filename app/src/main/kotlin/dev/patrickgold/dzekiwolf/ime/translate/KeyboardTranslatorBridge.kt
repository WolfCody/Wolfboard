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

import android.content.Context
import dev.patrickgold.florisboard.app.FlorisPreferenceModel
import dev.patrickgold.florisboard.ime.editor.EditorInstance
import dev.patrickgold.florisboard.ime.editor.InputAttributes
import dev.patrickgold.florisboard.ime.core.Subtype
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.florisboard.lib.android.showLongToastSync

/**
 * Connects [TranslatorSession] to the real keyboard: the text field (via [EditorInstance]), the
 * keyboard state and the active language. Kept apart from the session so the session stays free of
 * project classes.
 */
class KeyboardTranslatorHost(
    private val context: Context,
    private val editor: () -> EditorInstance,
    private val activeSubtype: () -> Subtype,
    private val isPasswordKeyVariation: () -> Boolean,
    private val isIncognito: () -> Boolean,
) : TranslatorHost {

    override fun blockedReason(): String? {
        val attributes = editor().activeInfo.inputAttributes
        val password = attributes.variation == InputAttributes.Variation.PASSWORD ||
            attributes.variation == InputAttributes.Variation.VISIBLE_PASSWORD ||
            attributes.variation == InputAttributes.Variation.WEB_PASSWORD ||
            isPasswordKeyVariation()
        return when {
            password -> "Переводчик не работает в полях пароля"
            isIncognito() -> "Переводчик выключен в режиме инкогнито"
            attributes.type != InputAttributes.Type.TEXT -> "Здесь переводчик недоступен: это не текстовое поле"
            else -> null
        }
    }

    override fun keyboardLanguage(): String? =
        TranslationLanguages.codeForKeyboardLanguage(activeSubtype().primaryLocale.languageTag())

    override fun selectedText(): String? =
        editor().activeContent.selectedText.toString().takeIf { it.isNotEmpty() }

    override fun supportsPreview(): Boolean = !editor().activeInfo.isRawInputEditor

    override fun showPreview(text: String) {
        editor().setTranslationPreview(text)
    }

    override fun finishPreview() {
        editor().finishTranslationPreview()
    }

    override fun clearPreview(restore: String?) {
        editor().clearTranslationPreview(restore)
    }

    override fun commitText(text: String) {
        editor().commitText(text)
    }

    override fun toast(text: String) {
        context.showLongToastSync(text)
    }
}

/** [TranslatorSettings] on top of the app preferences. Writes go through [scope] because JetPref writes suspend. */
class PrefsTranslatorSettings(
    private val prefs: FlorisPreferenceModel,
    private val scope: CoroutineScope,
) : TranslatorSettings {
    private val translator get() = prefs.translator

    override val enabled: Boolean get() = translator.enabled.get()
    override val live: Boolean get() = translator.live.get()
    override val favorites: List<String> get() = TranslationLanguages.parseFavorites(translator.languages.get())
    override val provider: String get() = translator.provider.get()

    override var source: String
        get() = translator.source.get()
        set(value) { scope.launch { translator.source.set(value) } }

    override var target: String
        get() = translator.target.get()
        set(value) { scope.launch { translator.target.set(value) } }

    override var noticeShown: Boolean
        get() = translator.noticeShown.get()
        set(value) { scope.launch { translator.noticeShown.set(value) } }
}
