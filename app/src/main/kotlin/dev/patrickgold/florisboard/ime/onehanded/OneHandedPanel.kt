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

package dev.patrickgold.florisboard.ime.onehanded

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ZoomOutMap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.patrickgold.florisboard.R
import dev.patrickgold.florisboard.app.FlorisPreferenceStore
import dev.patrickgold.florisboard.ime.input.LocalInputFeedbackController
import dev.patrickgold.florisboard.ime.keyboard.FlorisImeSizing
import dev.patrickgold.florisboard.ime.theme.FlorisImeUi
import dev.patrickgold.jetpref.datastore.model.observeAsState
import org.florisboard.lib.compose.stringRes
import kotlinx.coroutines.launch
import org.florisboard.lib.snygg.ui.SnyggColumn
import org.florisboard.lib.snygg.ui.SnyggIcon
import org.florisboard.lib.snygg.ui.SnyggIconButton

@Composable
fun RowScope.OneHandedPanel(
    modifier: Modifier = Modifier,
    panelSide: OneHandedMode,
    weight: Float,
) {
    val prefs by FlorisPreferenceStore
    val scope = rememberCoroutineScope()
    val inputFeedbackController = LocalInputFeedbackController.current
    val oneHandedScaleFactor by prefs.keyboard.oneHandedModeScaleFactor.observeAsState()

    SnyggColumn(
        FlorisImeUi.OneHandedPanel.elementName,
        modifier = modifier
            .weight(weight)
            .height(FlorisImeSizing.imeUiHeight()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly,
    ) {
        SnyggIconButton(
            FlorisImeUi.OneHandedPanelButton.elementName,
            onClick = {
                scope.launch {
                    inputFeedbackController.keyPress()
                    prefs.keyboard.oneHandedModeEnabled.set(false)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
        ) {
            SnyggIcon(
                modifier = Modifier.fillMaxWidth(),
                imageVector = Icons.Default.ZoomOutMap,
                contentDescription = stringRes(R.string.one_handed__close_btn_content_description),
            )
        }
        OneHandedZoomControl(
            value = oneHandedScaleFactor,
            onValueChange = { newValue ->
                scope.launch {
                    if (newValue != oneHandedScaleFactor) {
                        inputFeedbackController.keyPress()
                        prefs.keyboard.oneHandedModeScaleFactor.set(newValue)
                    }
                }
            },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        )

        SnyggIconButton(
            FlorisImeUi.OneHandedPanelButton.elementName,
            onClick = {
                scope.launch {
                    inputFeedbackController.keyPress()
                    prefs.keyboard.oneHandedMode.set(panelSide)
                }
            },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            SnyggIcon(
                modifier = Modifier.fillMaxWidth(),
                imageVector = if (panelSide == OneHandedMode.START) {
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft
                } else {
                    Icons.AutoMirrored.Filled.KeyboardArrowRight
                },
                contentDescription = stringRes(
                    if (panelSide == OneHandedMode.START) {
                        R.string.one_handed__move_start_btn_content_description
                    } else {
                        R.string.one_handed__move_end_btn_content_description
                    }
                ),
            )
        }
    }
}

@Composable
private fun OneHandedZoomControl(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var previewValue by remember(value) { mutableFloatStateOf(value.toFloat()) }
    val previewPercent = previewValue.toInt().coerceIn(
        ONE_HANDED_ZOOM_MIN_PERCENT,
        ONE_HANDED_ZOOM_MAX_PERCENT,
    )
    val accessibilityLabel = stringRes(R.string.pref__keyboard__one_handed_mode_scale_factor__label)
    val accessibilityValue = stringRes(R.string.unit__percent__symbol, "v" to previewPercent)

    Column(
        modifier = modifier.padding(vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = accessibilityValue,
            color = ZoomAccentColor,
            fontSize = 9.sp,
            maxLines = 1,
        )
        Canvas(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 5.dp)
                .pointerInput(value) {
                    detectTapGestures { position ->
                        val trackInset = 7.dp.toPx()
                        val trackBottom = (size.height - trackInset).coerceAtLeast(trackInset + 1f)
                        val selected = oneHandedZoomPercentFromPosition(
                            positionY = position.y,
                            trackTop = trackInset,
                            trackBottom = trackBottom,
                        )
                        previewValue = selected.toFloat()
                        if (selected != value) onValueChange(selected)
                    }
                }
                .pointerInput(value) {
                    val trackInset = 7.dp.toPx()
                    val trackTop = trackInset
                    val trackBottom = (size.height - trackInset).coerceAtLeast(trackTop + 1f)

                    fun updateFromPosition(positionY: Float) {
                        previewValue = oneHandedZoomPercentFromPosition(
                            positionY = positionY,
                            trackTop = trackTop,
                            trackBottom = trackBottom,
                        ).toFloat()
                    }

                    detectDragGestures(
                        onDragStart = { position -> updateFromPosition(position.y) },
                        onDragEnd = {
                            val selected = previewValue.toInt()
                            if (selected != value) onValueChange(selected)
                        },
                        onDragCancel = { previewValue = value.toFloat() },
                        onDrag = { change, _ ->
                            change.consume()
                            updateFromPosition(change.position.y)
                        },
                    )
                }
                .semantics {
                    contentDescription = accessibilityLabel
                    stateDescription = accessibilityValue
                    role = Role.Slider
                    progressBarRangeInfo = ProgressBarRangeInfo(
                        current = previewValue,
                        range = ONE_HANDED_ZOOM_MIN_PERCENT.toFloat()..ONE_HANDED_ZOOM_MAX_PERCENT.toFloat(),
                        steps = ONE_HANDED_ZOOM_MAX_PERCENT - ONE_HANDED_ZOOM_MIN_PERCENT - 1,
                    )
                },
        ) {
            val trackInset = 7.dp.toPx()
            val trackTop = trackInset
            val trackBottom = (size.height - trackInset).coerceAtLeast(trackTop + 1f)
            val thumbY = trackBottom - oneHandedZoomProgress(previewPercent) * (trackBottom - trackTop)
            val centerX = size.width / 2f

            drawLine(
                color = ZoomTrackColor,
                start = Offset(centerX, trackTop),
                end = Offset(centerX, trackBottom),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawLine(
                color = ZoomAccentColor,
                start = Offset(centerX, thumbY),
                end = Offset(centerX, trackBottom),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = ZoomThumbOutlineColor,
                radius = 6.5.dp.toPx(),
                center = Offset(centerX, thumbY),
            )
            drawCircle(
                color = ZoomAccentColor,
                radius = 4.dp.toPx(),
                center = Offset(centerX, thumbY),
            )
        }
    }
}

private val ZoomTrackColor = Color(0xFF4B151C)
private val ZoomAccentColor = Color(0xFFE50914)
private val ZoomThumbOutlineColor = Color(0xFFFFEDEF)
