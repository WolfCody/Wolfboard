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

package dev.patrickgold.dzekiwolf.app.pet

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class JackMotionTest {
    private fun JackMotion.run(seconds: Float, step: Float = 0.016f, each: (JackMotion) -> Unit = {}) {
        var t = 0f
        while (t < seconds) {
            update(step)
            each(this)
            t += step
        }
    }

    @Test
    fun `stays inside its range for a long time`() {
        val motion = JackMotion()
        motion.run(120f) {
            assertTrue(it.x in 0f..1f, "x=${it.x}")
            assertTrue(it.lift in 0f..JackMotion.POKE_LIFT, "lift=${it.lift}")
            assertTrue(it.facing == 1 || it.facing == -1)
            assertTrue(kotlin.math.abs(it.tilt) <= 6f, "tilt=${it.tilt}")
        }
    }

    @Test
    fun `idles looks around and walks`() {
        val motion = JackMotion()
        val seen = HashSet<JackMotion.Mode>()
        motion.run(120f) { seen.add(it.mode) }
        assertEquals(JackMotion.Mode.values().toSet(), seen)
    }

    @Test
    fun `walking moves in the facing direction`() {
        val motion = JackMotion()
        var before = motion.x
        motion.run(120f) {
            if (it.mode == JackMotion.Mode.WALK) {
                assertTrue((it.x - before) * it.facing >= -1e-6f, "moved against facing at x=${it.x}")
            }
            before = it.x
        }
    }

    @Test
    fun `poke makes a high jump and flashes the aura`() {
        val motion = JackMotion()
        motion.poke()
        assertEquals(1f, motion.flash)
        var highest = 0f
        motion.run(0.6f) { highest = maxOf(highest, it.lift) }
        assertTrue(highest > 1.4f, "highest=$highest")
        motion.run(1.0f)
        assertEquals(0f, motion.flash)
    }

    @Test
    fun `same seed gives the same walk`() {
        val a = JackMotion(seed = 42L)
        val b = JackMotion(seed = 42L)
        a.run(30f)
        b.run(30f)
        assertEquals(a.x, b.x)
        assertEquals(a.facing, b.facing)
        assertEquals(a.mode, b.mode)
    }
}
