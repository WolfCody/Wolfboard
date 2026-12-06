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

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.SentimentSatisfiedAlt
import androidx.compose.material.icons.filled.SmartButton
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.patrickgold.florisboard.BuildConfig
import dev.patrickgold.dzekiwolf.app.pet.WolfPetCompanion

/**
 * WolfBoard's home screen skin is adapted from the real DZW Wolfmeji/Hellbreaker
 * HUD: black/red/white/grey, mono terminal labels, caution stripes and chamfered
 * hardware-style frames. Only this screen is restyled; keyboard behavior and
 * the other settings screens keep their existing implementations.
 */
internal enum class HellWolfHomeDestination {
    LANGUAGES,
    THEMES,
    KEYBOARD,
    SMARTBAR,
    TYPING,
    GESTURES,
    CLIPBOARD,
    EMOJI,
    EXTENSIONS,
    OTHER,
    ABOUT,
}

private object HellWolfPalette {
    val background = Color(0xFF050505)
    val panel = Color(0xF2080808)
    val red = Color(0xFFFF2020)
    val redHot = Color(0xFFFF4A3A)
    val redTag = Color(0xFFC8252B)
    val redDark = Color(0xFF8A0F12)
    val white = Color(0xFFF2F2F2)
    val gray = Color(0xFFA6A6A6)
    val grayDim = Color(0xFF5A5A5A)
    val grid = Color(0xFF171010)
}

private data class HomeEntry(
    val title: String,
    val icon: ImageVector,
    val destination: HellWolfHomeDestination,
)

private val homeEntries = listOf(
    HomeEntry("Языки и раскладки", Icons.Default.Language, HellWolfHomeDestination.LANGUAGES),
    HomeEntry("Темы", Icons.Outlined.Palette, HellWolfHomeDestination.THEMES),
    HomeEntry("Клавиатура", Icons.Outlined.Keyboard, HellWolfHomeDestination.KEYBOARD),
    HomeEntry("Умная панель", Icons.Default.SmartButton, HellWolfHomeDestination.SMARTBAR),
    HomeEntry("Набор текста", Icons.Default.Spellcheck, HellWolfHomeDestination.TYPING),
    HomeEntry("Жесты и непрерывный ввод", Icons.Default.Gesture, HellWolfHomeDestination.GESTURES),
    HomeEntry("Буфер обмена", Icons.AutoMirrored.Outlined.Assignment, HellWolfHomeDestination.CLIPBOARD),
    HomeEntry("Эмодзи", Icons.Default.SentimentSatisfiedAlt, HellWolfHomeDestination.EMOJI),
    HomeEntry("Расширения & Дополнения", Icons.Default.Extension, HellWolfHomeDestination.EXTENSIONS),
    HomeEntry("Прочее", Icons.Outlined.Build, HellWolfHomeDestination.OTHER),
    HomeEntry("О приложении", Icons.Outlined.Info, HellWolfHomeDestination.ABOUT),
)

@Composable
internal fun HellWolfHomeContent(
    isImeEnabled: Boolean,
    isImeSelected: Boolean,
    onEnableIme: () -> Unit,
    onSelectIme: () -> Unit,
    onNavigate: (HellWolfHomeDestination) -> Unit,
) {
    // All motion is composition-scoped: it stops when the home screen leaves composition.
    val motion = rememberInfiniteTransition(label = "hellwolf-home")
    val scanProgress by motion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "scan-band",
    )
    val framePulse by motion.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "frame-pulse",
    )
    val statusPulse by motion.animateFloat(
        initialValue = 0.28f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "status-blink",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(HellWolfPalette.background)
            .drawBehind {
                // Wolfmeji-style red haze and dark vignette behind the technical grid.
                val center = Offset(size.width * 0.52f, size.height * 0.24f)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x25FF2020), Color(0x0C8A0F12), Color.Transparent),
                        center = center,
                        radius = size.maxDimension * 0.72f,
                    ),
                )
                val step = 44.dp.toPx()
                var x = 0f
                while (x <= size.width) {
                    drawLine(HellWolfPalette.grid, Offset(x, 0f), Offset(x, size.height), 1f)
                    x += step
                }
                var y = 0f
                while (y <= size.height) {
                    drawLine(HellWolfPalette.grid, Offset(0f, y), Offset(size.width, y), 1f)
                    y += step
                }
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Transparent, Color(0x77000000)),
                        center = Offset(size.width * 0.5f, size.height * 0.43f),
                        radius = size.maxDimension * 0.9f,
                    ),
                )
            }
            .drawWithContent {
                drawContent()
                // Slow, low-opacity scan band; no View, service, or wake lock is used.
                val bandHeight = 82.dp.toPx()
                val bandTop = scanProgress * (size.height + bandHeight) - bandHeight
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0x08FF2020),
                            Color(0x20FF2020),
                            Color(0x08FF2020),
                            Color.Transparent,
                        ),
                        startY = bandTop,
                        endY = bandTop + bandHeight,
                    ),
                    topLeft = Offset(0f, bandTop),
                    size = Size(size.width, bandHeight),
                )
            }
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        CautionStripe(scanProgress)

        Column(
            modifier = Modifier.drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x24FF2020), Color.Transparent),
                        center = Offset(size.width * 0.28f, size.height * 0.5f),
                        radius = size.width * 0.52f,
                    ),
                    radius = size.width * 0.52f,
                    center = Offset(size.width * 0.28f, size.height * 0.5f),
                )
            },
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = "DZW // WOLFBOARD",
                color = HellWolfPalette.white,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
            )
            Text(
                text = "KEYBOARD SYSTEM CONTROL TERMINAL",
                color = HellWolfPalette.gray,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                letterSpacing = 0.7.sp,
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "BUILD ${BuildConfig.VERSION_NAME}",
                    color = HellWolfPalette.gray,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .size(7.dp)
                            .background(
                                if (isImeEnabled && isImeSelected) {
                                    HellWolfPalette.red.copy(alpha = 0.28f + statusPulse * 0.72f)
                                } else {
                                    HellWolfPalette.grayDim
                                },
                                CircleShape,
                            ),
                    )
                    Text(
                        text = if (!isImeEnabled) "IME NOT ENABLED" else if (!isImeSelected) "IME NOT SELECTED" else "SYSTEM READY",
                        color = if (isImeEnabled && isImeSelected) HellWolfPalette.white else HellWolfPalette.redHot,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(HellWolfPalette.redDark),
        )

        if (!isImeEnabled) {
            HudActionPanel(
                label = "[ ENABLE WOLFBOARD KEYBOARD ]",
                detail = "INPUT METHOD IS NOT ENABLED",
                pulse = framePulse,
                onClick = onEnableIme,
            )
        } else if (!isImeSelected) {
            HudActionPanel(
                label = "[ SELECT WOLFBOARD ]",
                detail = "CHOOSE WOLFBOARD AS YOUR ACTIVE KEYBOARD",
                pulse = framePulse,
                onClick = onSelectIme,
            )
        }

        WolfPetCompanion()

        Text(
            text = "SETTINGS // SELECT MODULE",
            color = HellWolfPalette.gray,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            letterSpacing = 0.8.sp,
            modifier = Modifier.padding(start = 2.dp, top = 1.dp),
        )

        homeEntries.forEachIndexed { index, entry ->
            HudMenuEntry(
                title = entry.title,
                icon = entry.icon,
                accent = index == 0,
                pulse = framePulse,
                onClick = { onNavigate(entry.destination) },
            )
        }

        BootTerminalPanel(
            pulse = framePulse,
            isImeEnabled = isImeEnabled,
            isImeSelected = isImeSelected,
        )
    }
}

@Composable
private fun CautionStripe(phase: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .drawBehind {
                val stripe = 10.dp.toPx()
                val height = size.height
                var start = -height - (phase.coerceIn(0f, 1f) * stripe * 1.9f)
                while (start < size.width) {
                    val path = Path().apply {
                        moveTo(start, height)
                        lineTo(start + height * 0.8f, 0f)
                        lineTo(start + height * 0.8f + stripe, 0f)
                        lineTo(start + stripe, height)
                        close()
                    }
                    drawPath(path, HellWolfPalette.redDark)
                    start += stripe * 1.9f
                }
            },
    )
}

@Composable
private fun HudActionPanel(
    label: String,
    detail: String,
    pulse: Float,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawHudFrame(
                    color = HellWolfPalette.red.copy(alpha = if (pressed) 1f else 0.55f + pulse * 0.45f),
                    strokeWidth = 2.dp.toPx(),
                    chamfer = 13.dp.toPx(),
                    fillColor = if (pressed) HellWolfPalette.redDeep else HellWolfPalette.panel,
                    pulse = if (pressed) 1f else pulse,
                )
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 13.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(label, color = HellWolfPalette.white, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Text(detail, color = HellWolfPalette.gray, fontFamily = FontFamily.Monospace, fontSize = 9.sp)
    }
}

@Composable
private fun HudMenuEntry(
    title: String,
    icon: ImageVector,
    accent: Boolean,
    pulse: Float,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .drawBehind {
                drawHudFrame(
                    color = when {
                        pressed -> HellWolfPalette.redHot
                        accent -> HellWolfPalette.redTag.copy(alpha = 0.55f + pulse * 0.45f)
                        else -> HellWolfPalette.grayDim.copy(alpha = 0.78f)
                    },
                    strokeWidth = if (accent || pressed) 1.55.dp.toPx() else 1.dp.toPx(),
                    chamfer = 11.dp.toPx(),
                    fillColor = if (pressed) HellWolfPalette.redDeep else HellWolfPalette.panel,
                    pulse = if (accent) pulse else 0.65f,
                )
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (accent) HellWolfPalette.red else HellWolfPalette.gray,
            modifier = Modifier.height(22.dp),
        )
        Text(
            text = title,
            color = HellWolfPalette.white,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            modifier = Modifier.padding(start = 13.dp).weight(1f),
        )
        Text("›", color = if (accent) HellWolfPalette.red else HellWolfPalette.grayDim, fontSize = 24.sp)
    }
}

@Composable
private fun BootTerminalPanel(
    pulse: Float,
    isImeEnabled: Boolean,
    isImeSelected: Boolean,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 3.dp)
            .drawBehind {
                drawHudFrame(
                    color = HellWolfPalette.redDark.copy(alpha = 0.55f + pulse * 0.45f),
                    strokeWidth = 1.4.dp.toPx(),
                    chamfer = 10.dp.toPx(),
                    fillColor = HellWolfPalette.panel,
                    pulse = pulse,
                )
            }
            .padding(horizontal = 12.dp, vertical = 9.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "TTY0 // WOLFBOARD",
                    color = HellWolfPalette.redDark,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    letterSpacing = 0.55.sp,
                )
                Spacer(Modifier.weight(1f))
                repeat(3) { index ->
                    Box(
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .size(5.dp)
                            .background(
                                HellWolfPalette.red.copy(alpha = if (index == 0) pulse else 0.45f),
                            ),
                    )
                }
            }
            Text(
                text = "[BOOT] INITIALIZING WOLFBOARD...",
                color = HellWolfPalette.gray,
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
            )
            Text(
                text = "[BOOT] SMARTBAR ENGINE: READY",
                color = HellWolfPalette.gray,
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
            )
            Text(
                text = if (isImeEnabled && isImeSelected) {
                    "[READY] WAITING FOR INPUT..."
                } else {
                    "[READY] FINISH KEYBOARD SETUP"
                },
                color = HellWolfPalette.white,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
            )
        }
    }
}

/** Draws the same cut-corner hardware frame and small corner brackets as Wolfmeji. */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawHudFrame(
    color: Color,
    strokeWidth: Float,
    chamfer: Float,
    fillColor: Color = HellWolfPalette.panel,
    pulse: Float = 1f,
) {
    val c = chamfer.coerceAtMost(size.width / 3f).coerceAtMost(size.height / 2f)
    val inset = strokeWidth / 2f
    val left = inset
    val top = inset
    val right = size.width - inset
    val bottom = size.height - inset
    val path = Path().apply {
        moveTo(left + c, top)
        lineTo(right, top)
        lineTo(right, bottom - c)
        lineTo(right - c, bottom)
        lineTo(left, bottom)
        lineTo(left, top + c)
        close()
    }
    drawPath(path, fillColor)
    drawPath(
        path,
        color.copy(alpha = color.alpha * (0.62f + pulse.coerceIn(0f, 1f) * 0.38f)),
        style = Stroke(width = strokeWidth, cap = StrokeCap.Square),
    )

    val tick = 7.dp.toPx()
    val tickWidth = strokeWidth * 1.8f
    drawLine(color, androidx.compose.ui.geometry.Offset(right - tick, top + strokeWidth),
        androidx.compose.ui.geometry.Offset(right - strokeWidth, top + strokeWidth), tickWidth)
    drawLine(color, androidx.compose.ui.geometry.Offset(right - strokeWidth, top + strokeWidth),
        androidx.compose.ui.geometry.Offset(right - strokeWidth, top + tick), tickWidth)
    drawLine(color, androidx.compose.ui.geometry.Offset(left + strokeWidth, bottom - strokeWidth),
        androidx.compose.ui.geometry.Offset(left + tick, bottom - strokeWidth), tickWidth)
    drawLine(color, androidx.compose.ui.geometry.Offset(left + strokeWidth, bottom - strokeWidth),
        androidx.compose.ui.geometry.Offset(left + strokeWidth, bottom - tick), tickWidth)
}
