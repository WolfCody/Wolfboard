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

import java.util.Random
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.sin

/**
 * Behaviour of the wolf on the settings home: sits and breathes, looks around, and hops to a new
 * spot now and then. A tap ([poke]) makes him jump and flashes his aura. Pure logic, no Android,
 * so it can be tested on the JVM; [WolfCompanionView] only turns the numbers into pixels.
 */
internal class JackMotion(seed: Long = 7L) {
    enum class Mode { IDLE, WALK, LOOK }

    private val random = Random(seed)

    /** Horizontal position inside the walkable range, 0..1. */
    var x = 0.5f
        private set

    /** 1 = faces right, -1 = mirrored (faces left). */
    var facing = 1
        private set

    /** Height of the current hop, 0..[POKE_LIFT]; 1 is a normal hop apex. */
    var lift = 0f
        private set

    /** -1 squashed .. +1 stretched. */
    var squash = 0f
        private set

    /** Body tilt in degrees. */
    var tilt = 0f
        private set

    /** Extra aura brightness after a poke, 1 -> 0. */
    var flash = 0f
        private set

    var mode = Mode.IDLE
        private set

    private var modeTime = 0f
    private var modeDuration = 1.2f
    private var targetX = 0.5f
    private var hopPhase = 0f
    private var arrived = false
    private var pokeTime = -1f

    fun poke() {
        pokeTime = 0f
        flash = 1f
    }

    fun update(dtSeconds: Float) {
        val dt = dtSeconds.coerceIn(0f, 0.1f)
        flash = max(0f, flash - dt * FLASH_DECAY_PER_SECOND)
        modeTime += dt
        when (mode) {
            Mode.IDLE -> {
                lift = 0f
                squash = approach(squash, 0f, dt * 5f)
                tilt = approach(tilt, 0f, dt * 24f)
                if (modeTime >= modeDuration) chooseNext()
            }
            Mode.LOOK -> {
                val u = (modeTime / modeDuration).coerceIn(0f, 1f)
                lift = 0f
                squash = 0f
                tilt = sin(u * 2f * PI.toFloat()) * LOOK_TILT_DEGREES
                if (modeTime >= modeDuration) startIdle()
            }
            Mode.WALK -> walk(dt)
        }
        if (pokeTime >= 0f) {
            pokeTime += dt
            val u = pokeTime / POKE_SECONDS
            if (u >= 1f) {
                pokeTime = -1f
            } else {
                val arc = sin(u * PI.toFloat())
                if (arc * POKE_LIFT > lift) lift = arc * POKE_LIFT
                squash = max(squash, 0.6f * arc)
            }
        }
    }

    private fun walk(dt: Float) {
        val before = floor(hopPhase)
        hopPhase += dt / STEP_SECONDS
        val u = hopPhase - floor(hopPhase)
        val arc = sin(u * PI.toFloat())
        lift = arc
        squash = (2f * arc - 1f) * 0.8f
        tilt = sin(hopPhase * PI.toFloat()) * 2.5f
        if (!arrived) {
            x += facing * WALK_SPEED * arc * dt
            if ((facing > 0 && x >= targetX) || (facing < 0 && x <= targetX)) {
                x = targetX
                arrived = true
            }
        }
        x = x.coerceIn(0f, 1f)
        // Always finish the hop in progress, so he lands before he sits down.
        if (arrived && floor(hopPhase) > before) startIdle()
    }

    private fun chooseNext() {
        val roll = random.nextFloat()
        when {
            roll < 0.62f -> startWalk()
            roll < 0.86f -> startLook()
            else -> startIdle()
        }
    }

    private fun startIdle() {
        mode = Mode.IDLE
        modeTime = 0f
        modeDuration = 1.2f + random.nextFloat() * 1.8f
        lift = 0f
    }

    private fun startLook() {
        mode = Mode.LOOK
        modeTime = 0f
        modeDuration = 1.3f
    }

    private fun startWalk() {
        var target = MIN_X + (MAX_X - MIN_X) * random.nextFloat()
        var tries = 0
        while (abs(target - x) < MIN_TRAVEL && tries < 6) {
            target = MIN_X + (MAX_X - MIN_X) * random.nextFloat()
            tries++
        }
        if (abs(target - x) < MIN_TRAVEL) target = if (x < 0.5f) MAX_X else MIN_X
        targetX = target
        facing = if (target > x) 1 else -1
        mode = Mode.WALK
        modeTime = 0f
        hopPhase = 0f
        arrived = false
    }

    private fun approach(value: Float, target: Float, maxDelta: Float): Float = when {
        value < target -> minOf(value + maxDelta, target)
        value > target -> maxOf(value - maxDelta, target)
        else -> value
    }

    companion object {
        const val POKE_LIFT = 1.8f
        const val MIN_X = 0.06f
        const val MAX_X = 0.94f
        private const val MIN_TRAVEL = 0.18f
        private const val STEP_SECONDS = 0.42f
        private const val WALK_SPEED = 0.30f
        private const val POKE_SECONDS = 0.55f
        private const val LOOK_TILT_DEGREES = 5f
        private const val FLASH_DECAY_PER_SECOND = 1.6f
    }
}
