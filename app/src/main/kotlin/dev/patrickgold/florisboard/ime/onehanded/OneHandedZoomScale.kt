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

package dev.patrickgold.florisboard.ime.onehanded

import kotlin.math.roundToInt

internal const val ONE_HANDED_ZOOM_MIN_PERCENT = 70
internal const val ONE_HANDED_ZOOM_MAX_PERCENT = 94
internal const val ONE_HANDED_ZOOM_DEFAULT_PERCENT = 91

/** Maps a vertical slider position to the one-handed keyboard scale. Top is larger, bottom is smaller. */
internal fun oneHandedZoomPercentFromPosition(
    positionY: Float,
    trackTop: Float,
    trackBottom: Float,
): Int {
    val trackHeight = trackBottom - trackTop
    if (!positionY.isFinite() || !trackTop.isFinite() || !trackBottom.isFinite() || trackHeight <= 0f) {
        return ONE_HANDED_ZOOM_DEFAULT_PERCENT
    }

    val fraction = ((positionY - trackTop) / trackHeight).coerceIn(0f, 1f)
    return (
        ONE_HANDED_ZOOM_MAX_PERCENT -
            fraction * (ONE_HANDED_ZOOM_MAX_PERCENT - ONE_HANDED_ZOOM_MIN_PERCENT)
        ).roundToInt().coerceIn(ONE_HANDED_ZOOM_MIN_PERCENT, ONE_HANDED_ZOOM_MAX_PERCENT)
}

/** Returns a normalized 0..1 position for drawing the slider thumb. */
internal fun oneHandedZoomProgress(percent: Int): Float =
    (percent.coerceIn(ONE_HANDED_ZOOM_MIN_PERCENT, ONE_HANDED_ZOOM_MAX_PERCENT) - ONE_HANDED_ZOOM_MIN_PERCENT).toFloat() /
        (ONE_HANDED_ZOOM_MAX_PERCENT - ONE_HANDED_ZOOM_MIN_PERCENT)
