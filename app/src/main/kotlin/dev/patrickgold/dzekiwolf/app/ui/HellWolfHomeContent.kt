/*
 * Copyright (C) 2026 WolfBoard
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

package dev.patrickgold.dzekiwolf.app.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import dev.patrickgold.florisboard.BuildConfig

private val homeModules = listOf(
    HellWolfModule("Языки и раскладки", HellWolfHomeDestination.LANGUAGES),
    HellWolfModule("Темы", HellWolfHomeDestination.THEMES),
    HellWolfModule("Клавиатура", HellWolfHomeDestination.KEYBOARD),
    HellWolfModule("Умная панель", HellWolfHomeDestination.SMARTBAR),
    HellWolfModule("Переводчик", HellWolfHomeDestination.TRANSLATOR),
    HellWolfModule("Набор текста", HellWolfHomeDestination.TYPING),
    HellWolfModule("Жесты и непрерывный ввод", HellWolfHomeDestination.GESTURES),
    HellWolfModule("Буфер обмена", HellWolfHomeDestination.CLIPBOARD),
    HellWolfModule("Эмодзи", HellWolfHomeDestination.EMOJI),
    HellWolfModule("Расширения & Дополнения", HellWolfHomeDestination.EXTENSIONS),
    HellWolfModule("Прочее", HellWolfHomeDestination.OTHER),
    HellWolfModule("О приложении", HellWolfHomeDestination.ABOUT),
)

/**
 * The WolfBoard settings home. The HUD itself is a plain Android view ([HellWolfHomeView]) so it
 * looks and animates exactly like the wolfmeji control screen; Compose only hosts it.
 */
@Composable
internal fun HellWolfHomeContent(
    isImeEnabled: Boolean,
    isImeSelected: Boolean,
    onEnableIme: () -> Unit,
    onSelectIme: () -> Unit,
    onNavigate: (HellWolfHomeDestination) -> Unit,
) {
    val navigate by rememberUpdatedState(onNavigate)
    val enableIme by rememberUpdatedState(onEnableIme)
    val selectIme by rememberUpdatedState(onSelectIme)

    AndroidView(
        modifier = Modifier.fillMaxWidth(),
        factory = { context ->
            HellWolfHomeView(
                context = context,
                buildLabel = BuildConfig.VERSION_NAME,
                modules = homeModules,
                onModule = { navigate(it) },
                onEnableIme = { enableIme() },
                onSelectIme = { selectIme() },
            )
        },
        update = { view -> view.setImeState(isImeEnabled, isImeSelected) },
    )
}
