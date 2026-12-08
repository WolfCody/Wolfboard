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

package dev.patrickgold.florisboard.app.settings.translator

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.patrickgold.dzekiwolf.ime.translate.TranslationLanguages
import dev.patrickgold.florisboard.lib.compose.FlorisScreen
import dev.patrickgold.jetpref.datastore.model.observeAsState
import dev.patrickgold.jetpref.datastore.ui.ExperimentalJetPrefDatastoreUi
import dev.patrickgold.jetpref.datastore.ui.ListPreference
import dev.patrickgold.jetpref.datastore.ui.Preference
import dev.patrickgold.jetpref.datastore.ui.PreferenceGroup
import dev.patrickgold.jetpref.datastore.ui.SwitchPreference
import dev.patrickgold.jetpref.datastore.ui.listPrefEntries
import dev.patrickgold.jetpref.material.ui.JetPrefAlertDialog
import kotlinx.coroutines.launch

@OptIn(ExperimentalJetPrefDatastoreUi::class)
@Composable
fun TranslatorScreen() = FlorisScreen {
    title = "Переводчик"
    previewFieldVisible = true

    val scope = rememberCoroutineScope()
    var pickLanguages by remember { mutableStateOf(false) }

    content {
        val languagesCsv by prefs.translator.languages.observeAsState()
        val favorites = TranslationLanguages.parseFavorites(languagesCsv)

        SwitchPreference(
            prefs.translator.enabled,
            title = "Переводчик",
            summary = "Кнопка с глобусом в умной панели открывает панель перевода",
        )
        SwitchPreference(
            prefs.translator.live,
            title = "Переводить во время набора",
            summary = "Перевод появляется в поле с подчёркиванием, Enter вставляет его. " +
                "Выключено: перевод по кнопке на панели",
            enabledIf = { prefs.translator.enabled isEqualTo true },
        )

        PreferenceGroup(title = "Языки") {
            Preference(
                title = "Мои языки",
                summary = favorites.joinToString(" · ") { TranslationLanguages.get(it).nativeName },
                onClick = { pickLanguages = true },
                enabledIf = { prefs.translator.enabled isEqualTo true },
            )
            ListPreference(
                prefs.translator.provider,
                title = "Сервис перевода",
                entries = listPrefEntries {
                    entry("auto", "Google, при сбое MyMemory")
                    entry("google", "Только Google")
                    entry("mymemory", "Только MyMemory")
                },
                enabledIf = { prefs.translator.enabled isEqualTo true },
            )
        }

        PreferenceGroup(title = "Приватность") {
            Preference(
                title = "Куда уходит текст",
                summary = "Только то, что набрано в панели перевода, и только пока она открыта. " +
                    "Не работает в полях пароля и в режиме инкогнито. Клавиатура ничего не пишет в лог " +
                    "и не хранит переводы.",
                onClick = {},
            )
        }

        if (pickLanguages) {
            LanguagePickerDialog(
                selected = favorites,
                onDismiss = { pickLanguages = false },
                onConfirm = { chosen ->
                    pickLanguages = false
                    scope.launch { prefs.translator.languages.set(TranslationLanguages.joinFavorites(chosen)) }
                },
            )
        }
    }
}

@Composable
private fun LanguagePickerDialog(
    selected: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (Set<String>) -> Unit,
) {
    var chosen by remember { mutableStateOf(selected.toSet()) }
    JetPrefAlertDialog(
        title = "Мои языки (минимум 2)",
        confirmLabel = "Готово",
        dismissLabel = "Отмена",
        onDismiss = onDismiss,
        onConfirm = { onConfirm(chosen) },
    ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            for (language in TranslationLanguages.all) {
                val checked = language.code in chosen
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            chosen = if (checked) chosen - language.code else chosen + language.code
                        },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = {
                            chosen = if (checked) chosen - language.code else chosen + language.code
                        },
                    )
                    Text("${language.nativeName}  ·  ${language.russianName}")
                }
            }
        }
    }
}
