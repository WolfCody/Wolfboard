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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Translate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.patrickgold.florisboard.ime.keyboard.FlorisImeSizing
import dev.patrickgold.florisboard.ime.theme.FlorisImeUi
import dev.patrickgold.florisboard.keyboardManager
import org.florisboard.lib.snygg.ui.SnyggButton
import org.florisboard.lib.snygg.ui.SnyggColumn
import org.florisboard.lib.snygg.ui.SnyggIcon
import org.florisboard.lib.snygg.ui.SnyggIconButton
import org.florisboard.lib.snygg.ui.SnyggRow
import org.florisboard.lib.snygg.ui.SnyggSpacer
import org.florisboard.lib.snygg.ui.SnyggText

private const val TAIL_CHARS = 60

/** The last [TAIL_CHARS] characters of the typed text: the end is where the user is typing. */
internal fun tailOf(text: String): String {
    if (text.length <= TAIL_CHARS) return text
    var start = text.length - TAIL_CHARS
    if (Character.isLowSurrogate(text[start])) start++
    return "…" + text.substring(start)
}

/**
 * The translate bar, shown in place of the Smartbar while [TranslatorSession] is active. Two rows,
 * like the Gboard translator: languages on top (tap a language to switch it, the arrows swap them),
 * the typed text below. The translation itself appears underlined in the real text field.
 */
@Composable
fun TranslateBar() {
    val context = LocalContext.current
    val keyboardManager by context.keyboardManager()
    val session = keyboardManager.translator
    val state by session.state.collectAsState()
    val rowHeight = FlorisImeSizing.smartbarHeight

    SnyggColumn(modifier = Modifier.fillMaxWidth()) {
        // Row 1: back, [source] <-> [target], status, commit
        SnyggRow(
            elementName = FlorisImeUi.SmartbarCandidatesRow.elementName,
            modifier = Modifier.fillMaxWidth().height(rowHeight),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SnyggIconButton(
                elementName = FlorisImeUi.SmartbarSharedActionsToggle.elementName,
                onClick = { session.close(commit = true) },
                modifier = Modifier.sizeIn(maxHeight = rowHeight).aspectRatio(1f),
            ) {
                SnyggIcon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            LanguageChip(TranslationLanguages.get(state.source).nativeName) { session.cycleSource() }
            SnyggIconButton(
                elementName = FlorisImeUi.SmartbarExtendedActionsToggle.elementName,
                onClick = { session.swap() },
                modifier = Modifier.sizeIn(maxHeight = rowHeight).aspectRatio(1f),
            ) {
                SnyggIcon(imageVector = Icons.Default.SwapHoriz, contentDescription = "Swap languages")
            }
            LanguageChip(TranslationLanguages.get(state.target).nativeName) { session.cycleTarget() }
            Box(modifier = Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.CenterEnd) {
                val label = when (state.status) {
                    TranslatorSession.Status.WAITING -> "…"
                    TranslatorSession.Status.OFFLINE -> "нет сети"
                    TranslatorSession.Status.FAILED -> "ошибка"
                    TranslatorSession.Status.IDLE -> ""
                }
                if (label.isNotEmpty()) {
                    SnyggText(elementName = FlorisImeUi.SmartbarCandidateWord.elementName, text = label)
                }
            }
            if (!state.live) {
                SnyggIconButton(
                    elementName = FlorisImeUi.SmartbarExtendedActionsToggle.elementName,
                    onClick = { session.translateNow() },
                    modifier = Modifier.sizeIn(maxHeight = rowHeight).aspectRatio(1f),
                ) {
                    SnyggIcon(imageVector = Icons.Default.Translate, contentDescription = "Translate")
                }
            }
            SnyggIconButton(
                elementName = FlorisImeUi.SmartbarSharedActionsToggle.elementName,
                onClick = { session.enter() },
                modifier = Modifier.sizeIn(maxHeight = rowHeight).aspectRatio(1f),
            ) {
                SnyggIcon(imageVector = Icons.Default.Check, contentDescription = "Insert translation")
            }
        }

        // Row 2: the typed text and a clear button
        SnyggRow(
            elementName = FlorisImeUi.SmartbarCandidatesRow.elementName,
            modifier = Modifier.fillMaxWidth().height(rowHeight),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SnyggRow(
                elementName = FlorisImeUi.SmartbarTranslateField.elementName,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start,
            ) {
                SnyggIcon(
                    modifier = Modifier.alpha(0.6f),
                    imageVector = Icons.Default.Edit,
                )
                SnyggSpacer(modifier = Modifier.width(8.dp))
                if (state.buffer.isEmpty()) {
                    SnyggText(
                        modifier = Modifier.alpha(0.5f),
                        text = "Печатайте здесь — перевод появится в поле",
                    )
                } else {
                    SnyggText(text = tailOf(state.buffer))
                }
            }
            SnyggIconButton(
                elementName = FlorisImeUi.SmartbarExtendedActionsToggle.elementName,
                onClick = { session.clear() },
                modifier = Modifier.sizeIn(maxHeight = rowHeight).aspectRatio(1f),
            ) {
                SnyggIcon(imageVector = Icons.Default.Close, contentDescription = "Clear")
            }
        }
    }
}

@Composable
private fun LanguageChip(name: String, onClick: () -> Unit) {
    SnyggButton(
        elementName = FlorisImeUi.SmartbarTranslateChip.elementName,
        onClick = onClick,
        modifier = Modifier.fillMaxHeight(),
    ) {
        SnyggText(text = name)
    }
}
