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

package dev.patrickgold.florisboard.app.pet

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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import dev.patrickgold.florisboard.R
import kotlin.math.abs
import kotlin.math.sin

/**
 * A small in-app companion inspired by the owner's DZW wolfmeji project.
 *
 * The wolf is rendered only inside this Compose card. This view does not create
 * windows, services, notifications, or touch overlays and does not request any
 * special Android permissions.
 */
@Composable
fun WolfPetCompanion(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 5.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF080808)),
        border = BorderStroke(1.dp, Color(0xFF3A0608)),
    ) {
        Column(
            modifier = Modifier.padding(start = 14.dp, top = 12.dp, end = 14.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "WOLF // COMPANION",
                        color = Color(0xFFFF3038),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.1.sp,
                    )
                    Text(
                        text = "Your little wolf is exploring",
                        color = Color(0xFFA6A6A6),
                        fontSize = 12.sp,
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(text = "🐾", color = Color(0xFFFF3038), fontSize = 18.sp)
            }

            AndroidView(
                modifier = Modifier.fillMaxWidth().height(142.dp),
                factory = { context -> WolfPetView(context) },
                update = { },
            )
        }
    }
}

/**
 * Lightweight, self-contained view for the in-app pet. The sprite walks between
 * waypoints, turns around at the edges, and uses a soft step/breath motion.
 * Its Choreographer callback exists only while the view is attached and visible.
 */
private class WolfPetView(context: Context) : View(context) {
    private val sprite: Bitmap? = BitmapFactory.decodeResource(resources, R.drawable.wolf_pet)
    private val spritePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val auraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(
            0f,
            0f,
            1f,
            intArrayOf(0x35FF2020, 0x12FF2020, 0x00FF2020),
            floatArrayOf(0f, 0.62f, 1f),
            Shader.TileMode.CLAMP,
        )
    }
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x553A0608
        style = Paint.Style.FILL
    }
    private val floorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x553A0608
        strokeWidth = resources.displayMetrics.density
        style = Paint.Style.STROKE
    }
    private val destination = RectF()

    private var position = 0.18f
    private var direction = 1f
    private var stepPhase = 0f
    private var pauseSeconds = 0f
    private var lastFrameNanos = 0L
    private var frameLoopRunning = false

    private val frameCallback: Choreographer.FrameCallback = Choreographer.FrameCallback { frameTimeNanos ->
        if (!frameLoopRunning || !isAttachedToWindow || windowVisibility != VISIBLE) {
            stopFrameLoop()
        } else {
            val dt = if (lastFrameNanos == 0L) {
                0.016f
            } else {
                ((frameTimeNanos - lastFrameNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
            }
            lastFrameNanos = frameTimeNanos
            advance(dt)
            postInvalidateOnAnimation()
            Choreographer.getInstance().postFrameCallback(frameCallback)
        }
    }

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
        isClickable = false
        isFocusable = false
        contentDescription = null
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

    private fun advance(dt: Float) {
        if (pauseSeconds > 0f) {
            pauseSeconds = (pauseSeconds - dt).coerceAtLeast(0f)
        } else {
            position += direction * dt * 0.135f
            if (position >= 0.82f) {
                position = 0.82f
                direction = -1f
                pauseSeconds = 0.32f
            } else if (position <= 0.18f) {
                position = 0.18f
                direction = 1f
                pauseSeconds = 0.32f
            }
        }
        stepPhase += dt * if (pauseSeconds > 0f) 3.0f else 10.5f
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val bitmap = sprite ?: return
        if (width <= 0 || height <= 0) return

        val density = resources.displayMetrics.density
        val spriteHeight = minOf(height * 0.78f, width * 0.30f / (bitmap.width.toFloat() / bitmap.height))
        val spriteWidth = spriteHeight * bitmap.width.toFloat() / bitmap.height
        val halfWidth = spriteWidth * 0.5f
        val x = width * position
        val groundY = height * 0.84f
        val walking = if (pauseSeconds > 0f) 0.22f else 1f
        val bob = abs(sin(stepPhase * 1.9f)) * spriteHeight * 0.025f * walking
        val y = height * 0.53f - bob + sin(stepPhase * 0.7f) * density * 1.3f

        val auraRadius = spriteHeight * 0.72f
        canvas.save()
        canvas.translate(x, y + spriteHeight * 0.08f)
        canvas.scale(auraRadius, auraRadius)
        canvas.drawCircle(0f, 0f, 1f, auraPaint)
        canvas.restore()
        canvas.drawOval(
            x - spriteWidth * 0.38f,
            groundY - density * 3f,
            x + spriteWidth * 0.38f,
            groundY + density * 2f,
            shadowPaint,
        )
        canvas.drawLine(0f, groundY + density * 4f, width.toFloat(), groundY + density * 4f, floorPaint)

        val tilt = sin(stepPhase * 1.9f) * if (pauseSeconds > 0f) 1.0f else 2.4f
        destination.set(
            x - halfWidth,
            y - spriteHeight * 0.5f,
            x + halfWidth,
            y + spriteHeight * 0.5f,
        )
        canvas.save()
        canvas.rotate(tilt, x, y)
        if (direction < 0f) canvas.scale(-1f, 1f, x, y)
        canvas.drawBitmap(bitmap, null, destination, spritePaint)
        canvas.restore()
    }
}
