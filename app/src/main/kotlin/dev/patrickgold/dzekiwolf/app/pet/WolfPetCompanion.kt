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

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.view.MotionEvent
import android.view.View
import dev.patrickgold.dzekiwolf.app.ui.HudFrameDrawable
import dev.patrickgold.dzekiwolf.app.ui.HudMono
import dev.patrickgold.dzekiwolf.app.ui.HudMonoBold
import dev.patrickgold.dzekiwolf.app.ui.HudPalette
import dev.patrickgold.dzekiwolf.app.ui.hudDp
import dev.patrickgold.dzekiwolf.app.ui.hudSp
import dev.patrickgold.florisboard.R
import kotlin.math.sin

/**
 * WOLF // COMPANION card: Black Wolf Jack on a HUD panel, with the same soft red aura as in the
 * wolfmeji app. He breathes, looks around, hops from side to side, and jumps when tapped.
 * Driven by the home screen's frame loop through [tick]; nothing runs while the screen is hidden.
 *
 * WolfBoard Stage 5: the glowing-eye overlay ("red lasers") was removed. It was drawn at guessed
 * positions that did not match the artwork; the red pupils are already part of the sprite itself.
 *
 * The paired artwork's right half contains the clearly rendered Jack sprite. The old left-half
 * silhouette blended into the near-black HUD and made the mascot appear missing.
 */
internal class WolfCompanionView(context: Context) : View(context) {
    private val sprite: Bitmap? = BitmapFactory.decodeResource(resources, R.drawable.wolf_pet_pair)?.let { source ->
        val splitX = (source.width / 2).coerceAtMost(source.width - 1)
        Bitmap.createBitmap(source, splitX, 0, source.width - splitX, source.height)
    }
    private val motion = JackMotion()
    private val frame = HudFrameDrawable(
        hudDp(12f), hudDp(1.5f), HudPalette.RED_TAG, HudPalette.PANEL, hudDp(9f),
    )
    private val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = HudMonoBold
        color = 0xFFFF3038.toInt()
        textSize = hudSp(12f)
        letterSpacing = 0.08f
    }
    private val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = HudMono
        color = HudPalette.GRAY
        textSize = hudSp(9.5f)
    }
    private val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = HudMono
        color = HudPalette.GRAY_DIM
        textSize = hudSp(9.5f)
        textAlign = Paint.Align.RIGHT
    }
    private val spritePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val auraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(
            0f, 0f, 1f, intArrayOf(0xFFFF1A1A.toInt(), 0x00FF1A1A), floatArrayOf(0f, 1f), Shader.TileMode.CLAMP,
        )
    }
    private val floorPaint = Paint().apply {
        color = 0x553A0608
        strokeWidth = hudDp(1f)
        style = Paint.Style.STROKE
    }
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF000000.toInt() }
    private val dst = RectF()
    private val hit = RectF()
    private var t = 0f
    private var downInside = false

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
        contentDescription = "Black Wolf Jack companion. Tap to make him jump."
    }

    fun tick(dtMs: Long) {
        val dt = dtMs.coerceIn(0L, 100L) / 1000f
        t += dt
        motion.update(dt)
        frame.setPulse(0.5f + 0.5f * sin(t * 1.9f))
        invalidate()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        frame.setBounds(0, 0, w, h)
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        frame.draw(canvas)

        val padX = hudDp(12f)
        canvas.drawText("WOLF // COMPANION", padX, hudDp(21f), titlePaint)
        canvas.drawText("BLACK WOLF JACK // PATROL MODE", padX, hudDp(34f), subPaint)
        canvas.drawText("UNIT 01/01", w - padX, hudDp(21f), tagPaint)

        val bmp = sprite ?: return
        val top = hudDp(42f)
        val floorY = h - hudDp(18f)
        val hop = hudDp(14f)
        val spriteH = (floorY - top - hop * 0.2f) * 0.98f
        val spriteW = spriteH * bmp.width / bmp.height
        val minC = padX + spriteW / 2f
        val maxC = w - padX - spriteW / 2f
        val cx = minC + (maxC - minC).coerceAtLeast(0f) * motion.x
        val lift = motion.lift * hop
        val pulse = 0.5f + 0.5f * sin(t * 2.6f)

        // Aura, clipped to the panel.
        canvas.save()
        canvas.clipRect(hudDp(2f), hudDp(2f), w - hudDp(2f), h - hudDp(2f))
        auraPaint.alpha = ((70f + 70f * pulse + 90f * motion.flash)).toInt().coerceIn(0, 255)
        val auraR = spriteH * (0.95f + 0.06f * pulse + 0.30f * motion.flash)
        canvas.translate(cx, floorY - lift - spriteH * 0.48f)
        canvas.scale(auraR, auraR)
        canvas.drawCircle(0f, 0f, 1f, auraPaint)
        canvas.restore()

        // Floor line and hop shadow.
        canvas.drawLine(padX, floorY + hudDp(3f), w - padX, floorY + hudDp(3f), floorPaint)
        shadowPaint.alpha = (150f * (1f - 0.35f * motion.lift.coerceAtMost(1.5f))).toInt().coerceIn(0, 255)
        val shadowRx = spriteW * 0.34f * (1f - 0.12f * motion.lift.coerceAtMost(1.5f))
        canvas.drawOval(cx - shadowRx, floorY + hudDp(0.5f), cx + shadowRx, floorY + hudDp(5.5f), shadowPaint)

        val breathe = 1f + 0.012f * sin(t * 2.2f)
        val sx = 1f - 0.05f * motion.squash
        val sy = (1f + 0.07f * motion.squash) * breathe
        canvas.save()
        canvas.translate(cx, floorY - lift)
        canvas.rotate(motion.tilt)
        canvas.scale(sx * motion.facing, sy)
        dst.set(-spriteW / 2f, -spriteH, spriteW / 2f, 0f)
        canvas.drawBitmap(bmp, null, dst, spritePaint)
        canvas.restore()

        hit.set(cx - spriteW / 2f, floorY - lift - spriteH, cx + spriteW / 2f, floorY - lift)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downInside = hit.contains(event.x, event.y)
                return downInside
            }
            MotionEvent.ACTION_UP -> {
                val was = downInside
                downInside = false
                if (was && hit.contains(event.x, event.y)) {
                    motion.poke()
                    performClick()
                }
                return was
            }
            MotionEvent.ACTION_CANCEL -> {
                downInside = false
                return false
            }
        }
        return downInside
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}
