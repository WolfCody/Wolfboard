/*
 * Copyright (C) 2021-2025 The FlorisBoard Contributors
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

package dev.patrickgold.florisboard.app.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import dev.patrickgold.florisboard.R
import dev.patrickgold.florisboard.app.LocalNavController
import dev.patrickgold.florisboard.app.Routes
import dev.patrickgold.florisboard.lib.compose.FlorisScreen
import dev.patrickgold.florisboard.lib.util.InputMethodUtils
import dev.patrickgold.dzekiwolf.app.ui.HellWolfHomeContent
import dev.patrickgold.dzekiwolf.app.ui.HellWolfHomeDestination

@Composable
fun HomeScreen() = FlorisScreen {
    // HellWolfUi draws its own DZW terminal header instead of the default Material app bar.
    title = ""
    containerColor = Color(0xFF050505)
    topBarVisible = false
    navigationIconVisible = false
    previewFieldVisible = true
    previewFieldHellWolfUi = true

    val navController = LocalNavController.current
    val context = LocalContext.current

    content {
        val isWolfBoardEnabled by InputMethodUtils.observeIsFlorisboardEnabled(foregroundOnly = true)
        val isWolfBoardSelected by InputMethodUtils.observeIsFlorisboardSelected(foregroundOnly = true)

        HellWolfHomeContent(
            isImeEnabled = isWolfBoardEnabled,
            isImeSelected = isWolfBoardSelected,
            onEnableIme = { InputMethodUtils.showImeEnablerActivity(context) },
            onSelectIme = { InputMethodUtils.showImePicker(context) },
            onNavigate = { destination ->
                when (destination) {
                    HellWolfHomeDestination.LANGUAGES -> navController.navigate(Routes.Settings.Localization)
                    HellWolfHomeDestination.THEMES -> navController.navigate(Routes.Settings.Theme)
                    HellWolfHomeDestination.KEYBOARD -> navController.navigate(Routes.Settings.Keyboard)
                    HellWolfHomeDestination.SMARTBAR -> navController.navigate(Routes.Settings.Smartbar)
                    HellWolfHomeDestination.TRANSLATOR -> navController.navigate(Routes.Settings.Translator)
                    HellWolfHomeDestination.TYPING -> navController.navigate(Routes.Settings.Typing)
                    HellWolfHomeDestination.GESTURES -> navController.navigate(Routes.Settings.Gestures)
                    HellWolfHomeDestination.CLIPBOARD -> navController.navigate(Routes.Settings.Clipboard)
                    HellWolfHomeDestination.EMOJI -> navController.navigate(Routes.Settings.Media)
                    HellWolfHomeDestination.EXTENSIONS -> navController.navigate(Routes.Ext.Home)
                    HellWolfHomeDestination.OTHER -> navController.navigate(Routes.Settings.Other)
                    HellWolfHomeDestination.ABOUT -> navController.navigate(Routes.Settings.About)
                }
            },
        )
    }
}
