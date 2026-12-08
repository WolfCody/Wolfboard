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

import kotlin.test.Test
import kotlin.test.assertEquals

class OneHandedZoomScaleTest {
    @Test
    fun `top of slider selects maximum size`() {
        assertEquals(
            ONE_HANDED_ZOOM_MAX_PERCENT,
            oneHandedZoomPercentFromPosition(positionY = 0f, trackTop = 0f, trackBottom = 100f),
        )
    }

    @Test
    fun `bottom of slider selects minimum size`() {
        assertEquals(
            ONE_HANDED_ZOOM_MIN_PERCENT,
            oneHandedZoomPercentFromPosition(positionY = 100f, trackTop = 0f, trackBottom = 100f),
        )
    }

    @Test
    fun `middle of slider maps to midpoint`() {
        assertEquals(
            82,
            oneHandedZoomPercentFromPosition(positionY = 50f, trackTop = 0f, trackBottom = 100f),
        )
    }

    @Test
    fun `touch positions outside the track are clamped`() {
        assertEquals(
            ONE_HANDED_ZOOM_MAX_PERCENT,
            oneHandedZoomPercentFromPosition(positionY = -20f, trackTop = 0f, trackBottom = 100f),
        )
        assertEquals(
            ONE_HANDED_ZOOM_MIN_PERCENT,
            oneHandedZoomPercentFromPosition(positionY = 120f, trackTop = 0f, trackBottom = 100f),
        )
    }

    @Test
    fun `invalid track falls back to the saved default`() {
        assertEquals(
            ONE_HANDED_ZOOM_DEFAULT_PERCENT,
            oneHandedZoomPercentFromPosition(positionY = 10f, trackTop = 20f, trackBottom = 20f),
        )
        assertEquals(
            ONE_HANDED_ZOOM_DEFAULT_PERCENT,
            oneHandedZoomPercentFromPosition(positionY = Float.NaN, trackTop = 0f, trackBottom = 100f),
        )
    }

    @Test
    fun `progress is clamped for drawing`() {
        assertEquals(0f, oneHandedZoomProgress(ONE_HANDED_ZOOM_MIN_PERCENT))
        assertEquals(1f, oneHandedZoomProgress(ONE_HANDED_ZOOM_MAX_PERCENT))
        assertEquals(0.5f, oneHandedZoomProgress(82))
        assertEquals(1f, oneHandedZoomProgress(100))
    }
}
