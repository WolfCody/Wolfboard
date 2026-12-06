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

package dev.patrickgold.florisboard.lib.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.patrickgold.florisboard.R
import dev.patrickgold.florisboard.lib.util.InputMethodUtils
import org.florisboard.lib.android.showShortToastSync
import org.florisboard.lib.android.showShortToast
import org.florisboard.lib.compose.stringRes
import org.florisboard.lib.compose.verticalTween

private const val AnimationDuration = 200

private val PreviewEnterTransition = EnterTransition.verticalTween(AnimationDuration)
private val PreviewExitTransition = ExitTransition.verticalTween(AnimationDuration)

val LocalPreviewFieldController = staticCompositionLocalOf<PreviewFieldController?> { null }

@Composable
fun rememberPreviewFieldController(): PreviewFieldController {
    return remember { PreviewFieldController() }
}

class PreviewFieldController {
    val focusRequester = FocusRequester()
    var isVisible by mutableStateOf(false)
    var useHellWolfUi by mutableStateOf(false)
    var text by mutableStateOf(TextFieldValue(""))
}

@Composable
fun PreviewKeyboardField(
    controller: PreviewFieldController,
    modifier: Modifier = Modifier,
    hint: String = stringRes(R.string.settings__preview_keyboard),
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val useHellWolfUi = controller.useHellWolfUi
    val wolfRed = Color(0xFFFF2020)
    val wolfWhite = Color(0xFFF2F2F2)
    val wolfGray = Color(0xFFA6A6A6)
    val wolfPanel = Color(0xFF080808)

    AnimatedVisibility(
        visible = controller.isVisible,
        enter = PreviewEnterTransition,
        exit = PreviewExitTransition,
    ) {
        SelectionContainer {
            TextField(
                modifier = modifier
                    .height(56.dp)
                    .fillMaxWidth()
                    .then(
                        if (useHellWolfUi) {
                            Modifier.drawWithContent {
                                drawContent()
                                val stroke = 1.5.dp.toPx()
                                val cut = 12.dp.toPx()
                                val inset = stroke / 2f
                                val left = inset
                                val top = inset
                                val right = size.width - inset
                                val bottom = size.height - inset
                                val frame = Path().apply {
                                    moveTo(left + cut, top)
                                    lineTo(right, top)
                                    lineTo(right, bottom - cut)
                                    lineTo(right - cut, bottom)
                                    lineTo(left, bottom)
                                    lineTo(left, top + cut)
                                    close()
                                }
                                drawPath(frame, wolfRed, style = Stroke(width = stroke))
                                val tick = 7.dp.toPx()
                                val tickWidth = stroke * 1.8f
                                drawLine(wolfRed, androidx.compose.ui.geometry.Offset(right - tick, top + stroke),
                                    androidx.compose.ui.geometry.Offset(right - stroke, top + stroke), tickWidth)
                                drawLine(wolfRed, androidx.compose.ui.geometry.Offset(right - stroke, top + stroke),
                                    androidx.compose.ui.geometry.Offset(right - stroke, top + tick), tickWidth)
                                drawLine(wolfRed, androidx.compose.ui.geometry.Offset(left + stroke, bottom - stroke),
                                    androidx.compose.ui.geometry.Offset(left + tick, bottom - stroke), tickWidth)
                                drawLine(wolfRed, androidx.compose.ui.geometry.Offset(left + stroke, bottom - stroke),
                                    androidx.compose.ui.geometry.Offset(left + stroke, bottom - tick), tickWidth)
                            }
                        } else {
                            Modifier
                        },
                    )
                    .onPreviewKeyEvent { event ->
                        if (event.key == Key.Back) {
                            focusManager.clearFocus()
                        }
                        false
                    }
                    .focusRequester(controller.focusRequester),
                value = controller.text,
                onValueChange = { controller.text = it },
                textStyle = LocalTextStyle.current.copy(
                    textDirection = TextDirection.ContentOrLtr,
                    color = if (useHellWolfUi) wolfWhite else LocalTextStyle.current.color,
                    fontFamily = if (useHellWolfUi) FontFamily.Monospace else LocalTextStyle.current.fontFamily,
                    fontSize = if (useHellWolfUi) 12.sp else LocalTextStyle.current.fontSize,
                ),
                placeholder = {
                    Text(
                        text = hint,
                        color = if (useHellWolfUi) wolfGray else LocalTextStyle.current.color,
                        fontFamily = if (useHellWolfUi) FontFamily.Monospace else LocalTextStyle.current.fontFamily,
                        fontSize = if (useHellWolfUi) 11.sp else LocalTextStyle.current.fontSize,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1,
                    )
                },
                leadingIcon = {
                    if (useHellWolfUi) {
                        Text(
                            text = "//",
                            color = wolfRed,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                        )
                    }
                },
                trailingIcon = {
                    Row {
                        IconButton(onClick = {
                            if (!InputMethodUtils.showImePicker(context)) {
                                context.showShortToastSync("Error: InputMethodManager service not available!")
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Default.Keyboard,
                                contentDescription = null,
                                tint = if (useHellWolfUi) wolfRed else Color.Unspecified,
                            )
                        }
                    }
                },
                keyboardActions = KeyboardActions(
                    onDone = { focusManager.clearFocus() },
                ),
                keyboardOptions = KeyboardOptions(autoCorrectEnabled = true),
                singleLine = true,
                shape = RectangleShape,
                colors = if (useHellWolfUi) {
                    TextFieldDefaults.colors(
                        focusedTextColor = wolfWhite,
                        unfocusedTextColor = wolfWhite,
                        focusedContainerColor = wolfPanel,
                        unfocusedContainerColor = wolfPanel,
                        focusedPlaceholderColor = wolfGray,
                        unfocusedPlaceholderColor = wolfGray,
                        cursorColor = wolfRed,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                    )
                } else {
                    TextFieldDefaults.colors(
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                    )
                },
            )
        }
    }
}
