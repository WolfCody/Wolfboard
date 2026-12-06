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
import android.view.Choreographer
import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import dev.patrickgold.florisboard.R
import kotlin.math.sin

/**
 * WolfBoard's paired companion banner.
 *
 * The original DzekiWolf sprite and the friendly companion sprite share the
 * same amount of visual space. The animation stays in this in-app view only:
 * it creates no overlay, service, notification, or extra permission.
 */
@Composable
fun WolfPetCompanion(
    modifier: Modifier = Modifier,
    auraPulse: Float = 1f,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .height(170.dp)
            .drawBehind {
                val stroke = 1.5.dp.toPx()
                val cut = 12.dp.toPx()
                val path = Path().apply {
                    moveTo(cut, stroke / 2f)
                    lineTo(size.width - stroke / 2f, stroke / 2f)
                    lineTo(size.width - stroke / 2f, size.height - cut)
                    lineTo(size.width - cut, size.height - stroke / 2f)
                    lineTo(stroke / 2f, size.height - stroke / 2f)
                    lineTo(stroke / 2f, cut)
                    close()
                }
                drawPath(path, Color(0xF2080808))
                drawPath(
                    path,
                    Color(0xFFC8252B).copy(alpha = 0.55f + auraPulse.coerceIn(0f, 1f) * 0.45f),
                    style = Stroke(width = stroke),
                )
                // HellWolfUi corner brackets.
                val tick = 9.dp.toPx()
                val red = Color(0xFFFF2020)
                drawLine(red, androidx.compose.ui.geometry.Offset(size.width - tick, stroke), androidx.compose.ui.geometry.Offset(size.width - stroke, stroke), 2.dp.toPx())
                drawLine(red, androidx.compose.ui.geometry.Offset(size.width - stroke, stroke), androidx.compose.ui.geometry.Offset(size.width - stroke, tick), 2.dp.toPx())
                drawLine(red, androidx.compose.ui.geometry.Offset(stroke, size.height - stroke), androidx.compose.ui.geometry.Offset(tick, size.height - stroke), 2.dp.toPx())
                drawLine(red, androidx.compose.ui.geometry.Offset(stroke, size.height - tick), androidx.compose.ui.geometry.Offset(stroke, size.height - stroke), 2.dp.toPx())
            }
            .padding(horizontal = 12.dp, vertical = 9.dp),
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "WOLF // COMPANION",
                        color = Color(0xFFFF3038),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.0.sp,
                    )
                    Text(
                        text = "YOUR TWO WOLVES ARE EXPLORING",
                        color = Color(0xFFA6A6A6),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                    )
                }
                Text(
                    text = "PAIR 02/02",
                    color = Color(0xFF5A5A5A),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                )
            }
            AndroidView(
                modifier = Modifier.fillMaxWidth().weight(1f),
                factory = { context -> WolfPetView(context).also { it.setAuraPulse(auraPulse) } },
                update = { it.setAuraPulse(auraPulse) },
            )
        }
    }
}

/**
 * A light breathing/bobbing loop, active only while this view is attached and
 * visible. Both characters are rendered at equal scale in fixed left/right slots.
 */
private class WolfPetView(context: Context) : View(context) {
    private val pairedSprite: Bitmap? = BitmapFactory.decodeResource(resources, R.drawable.wolf_pet_pair)
    private val spritePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(
            0f, 0f, 1f,
            intArrayOf(0x45FF2020, 0x18FF2020, 0x00FF2020),
            floatArrayOf(0f, 0.58f, 1f),
            Shader.TileMode.CLAMP,
        )
    }
    private val floorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x553A0608
        strokeWidth = resources.displayMetrics.density
        style = Paint.Style.STROKE
    }
    private val destination = RectF()
    private var phase = 0f
    private var lastFrameNanos = 0L
    private var frameLoopRunning = false

    fun setAuraPulse(pulse: Float) {
        glowPaint.alpha = (150 + 105 * pulse.coerceIn(0f, 1f)).toInt()
        invalidate()
    }

    private val frameCallback: Choreographer.FrameCallback = Choreographer.FrameCallback { frameTimeNanos ->
        if (!frameLoopRunning || !isAttachedToWindow || windowVisibility != VISIBLE) {
            stopFrameLoop()
        } else {
            val dt = if (lastFrameNanos == 0L) 0.016f
            else ((frameTimeNanos - lastFrameNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastFrameNanos = frameTimeNanos
            phase += dt
            postInvalidateOnAnimation()
            Choreographer.getInstance().postFrameCallback(frameCallback)
        }
    }

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
        isClickable = false
        isFocusable = false
        contentDescription = "Two WolfBoard wolf companions"
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        startFrameLoop()
    }

    override fun onDetachedFromWindow() {
        stopFrameLoop()
        super.onDetachedFromWindow()
    }

    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        if (visibility == VISIBLE) startFrameLoop() else stopFrameLoop()
    }

    private fun startFrameLoop() {
        if (frameLoopRunning || !isAttachedToWindow || windowVisibility != VISIBLE) return
        frameLoopRunning = true
        lastFrameNanos = 0L
        Choreographer.getInstance().postFrameCallback(frameCallback)
    }

    private fun stopFrameLoop() {
        if (!frameLoopRunning) return
        frameLoopRunning = false
        Choreographer.getInstance().removeFrameCallback(frameCallback)
        lastFrameNanos = 0L
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width <= 0 || height <= 0) return

        val density = resources.displayMetrics.density
        val firstX = width * 0.27f
        val secondX = width * 0.73f
        val radius = minOf(width * 0.22f, height * 0.58f)
        drawGlow(canvas, firstX, height * 0.54f, radius)
        drawGlow(canvas, secondX, height * 0.54f, radius)

        val bob = sin(phase * 2.0f) * density * 1.8f
        pairedSprite?.let { bitmap ->
            val aspect = bitmap.width.toFloat() / bitmap.height.toFloat()
            val maxHeight = height * 0.90f
            val maxWidth = width * 0.94f
            val spriteHeight = minOf(maxHeight, maxWidth / aspect)
            val spriteWidth = spriteHeight * aspect
            destination.set(
                (width - spriteWidth) / 2f,
                height * 0.51f - spriteHeight / 2f - bob,
                (width + spriteWidth) / 2f,
                height * 0.51f + spriteHeight / 2f - bob,
            )
            canvas.drawBitmap(bitmap, null, destination, spritePaint)
        }

        canvas.drawLine(
            width * 0.08f,
            height * 0.94f,
            width * 0.92f,
            height * 0.94f,
            floorPaint,
        )
    }

    private fun drawGlow(canvas: Canvas, x: Float, y: Float, radius: Float) {
        canvas.save()
        canvas.translate(x, y)
        canvas.scale(radius, radius)
        canvas.drawCircle(0f, 0f, 1f, glowPaint)
        canvas.restore()
    }

}
