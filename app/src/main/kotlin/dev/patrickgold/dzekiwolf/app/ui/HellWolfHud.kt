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

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.util.TypedValue
import android.view.MotionEvent
import android.view.View
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin

/*
 * WolfBoard HUD building blocks, ported from the DZW wolfmeji control screen so the settings
 * home feels like the same app family: near-black backdrop with a faint grid and a slow red
 * scan band, moving caution stripe, blinking status dot, chamfered pulsing frames with a press
 * fill, and a typed-out terminal log. Pure Android views, no extra dependencies.
 */

/** Black / red / white / grey only. Same values as the wolfmeji HUD. */
internal object HudPalette {
    val BG = 0xFF050505.toInt()
    val PANEL = 0xF2080808.toInt()
    val RED = 0xFFFF2020.toInt()
    val RED_HOT = 0xFFFF4A3A.toInt()
    val RED_TAG = 0xFFC8252B.toInt()
    val RED_DARK = 0xFF8A0F12.toInt()
    val WHITE = 0xFFF2F2F2.toInt()
    val GRAY = 0xFFA6A6A6.toInt()
    val GRAY_DIM = 0xFF5A5A5A.toInt()
    val WARN = 0xFFFF6A2A.toInt()
}

internal val HudMono: Typeface = Typeface.MONOSPACE
internal val HudMonoBold: Typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)

internal fun Context.hudDp(v: Float): Float = v * resources.displayMetrics.density
internal fun Context.hudDpi(v: Float): Int = (v * resources.displayMetrics.density + 0.5f).toInt()
internal fun Context.hudSp(v: Float): Float =
    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v, resources.displayMetrics)

internal fun View.hudDp(v: Float): Float = context.hudDp(v)
internal fun View.hudDpi(v: Float): Int = context.hudDpi(v)
internal fun View.hudSp(v: Float): Float = context.hudSp(v)

/** Rectangle with the top-left and bottom-right corners cut off: the "military hardware" outline. */
internal fun hudChamferPath(path: Path, l: Float, t: Float, r: Float, b: Float, c: Float) {
    path.reset()
    path.moveTo(l + c, t)
    path.lineTo(r, t)
    path.lineTo(r, b - c)
    path.lineTo(r - c, b)
    path.lineTo(l, b)
    path.lineTo(l, t + c)
    path.close()
}

/** Chamfered panel background with small corner brackets. */
internal class HudFrameDrawable(
    private val chamfer: Float,
    private val stroke: Float,
    strokeColor: Int,
    fillColor: Int,
    private val tick: Float = 0f,
) : Drawable() {
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = fillColor
    }
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = stroke
        color = strokeColor
        strokeJoin = Paint.Join.MITER
    }
    private val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = stroke * 2.2f
        color = strokeColor
    }
    private val path = Path()
    private var baseAlpha = Color.alpha(strokeColor)

    fun setFill(color: Int) {
        if (fillPaint.color == color) return
        fillPaint.color = color
        invalidateSelf()
    }

    /** Changes the outline colour. */
    fun setStroke(color: Int) {
        baseAlpha = Color.alpha(color)
        linePaint.color = color
        tickPaint.color = color
        invalidateSelf()
    }

    /** 0..1: brightness of the outline (the pulsing frame). */
    fun setPulse(p: Float) {
        val a = (baseAlpha * (0.55f + 0.45f * p)).toInt().coerceIn(0, 255)
        linePaint.alpha = a
        tickPaint.alpha = a
        invalidateSelf()
    }

    override fun onBoundsChange(bounds: Rect) {
        val i = stroke / 2f
        hudChamferPath(path, bounds.left + i, bounds.top + i, bounds.right - i, bounds.bottom - i, chamfer)
    }

    override fun draw(canvas: Canvas) {
        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, linePaint)
        if (tick > 0f) {
            val b = bounds
            val i = stroke * 1.6f
            canvas.drawLine(b.right - i - tick, b.top + i, b.right - i, b.top + i, tickPaint)
            canvas.drawLine(b.right - i, b.top + i, b.right - i, b.top + i + tick, tickPaint)
            canvas.drawLine(b.left + i, b.bottom - i, b.left + i + tick, b.bottom - i, tickPaint)
            canvas.drawLine(b.left + i, b.bottom - i - tick, b.left + i, b.bottom - i, tickPaint)
        }
    }

    override fun setAlpha(alpha: Int) {
        fillPaint.alpha = alpha
        invalidateSelf()
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        fillPaint.colorFilter = colorFilter
        linePaint.colorFilter = colorFilter
        tickPaint.colorFilter = colorFilter
        invalidateSelf()
    }

    @Suppress("OVERRIDE_DEPRECATION")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}

/**
 * Almost-black backdrop with a barely visible grid, a slow red scan band and a vignette.
 * Painted by the home view itself (before its children), so it always has the right size.
 */
internal class HudBackdrop(private val context: Context) {
    private var t = 0f
    private var acc = 0f
    private var bandH = 0f
    private val grid = Paint().apply {
        color = 0xFF140A0A.toInt()
        strokeWidth = context.hudDp(1f)
    }
    private val bandPaint = Paint()
    private val vignette = Paint()

    fun resize(w: Int, h: Int) {
        if (w <= 0 || h <= 0) return
        vignette.shader = RadialGradient(
            w / 2f, h * 0.45f, hypot(w.toFloat(), h.toFloat()) * 0.6f,
            intArrayOf(0x00000000, 0xCC000000.toInt()), floatArrayOf(0.45f, 1f), Shader.TileMode.CLAMP,
        )
        bandH = context.hudDp(90f)
        bandPaint.shader = LinearGradient(
            0f, 0f, 0f, bandH, intArrayOf(0x00FF2020, 0x16FF2020, 0x00FF2020), null, Shader.TileMode.CLAMP,
        )
    }

    /** @return true when the backdrop needs a redraw (about 20 times per second). */
    fun tick(dtMs: Long): Boolean {
        t += dtMs / 1000f
        acc += dtMs
        if (acc >= 50f) {
            acc = 0f
            return true
        }
        return false
    }

    fun draw(canvas: Canvas, w: Float, h: Float) {
        if (w <= 0f || h <= 0f) return
        canvas.drawColor(HudPalette.BG)
        val step = context.hudDp(34f)
        var x = 0f
        while (x < w) {
            canvas.drawLine(x, 0f, x, h, grid)
            x += step
        }
        var y = 0f
        while (y < h) {
            canvas.drawLine(0f, y, w, y, grid)
            y += step
        }
        val by = ((t * context.hudDp(70f)) % (h + bandH)) - bandH
        canvas.save()
        canvas.translate(0f, by)
        canvas.drawRect(0f, 0f, w, bandH, bandPaint)
        canvas.restore()
        canvas.drawRect(0f, 0f, w, h, vignette)
    }
}

/** Red/black diagonal caution stripe that slowly crawls sideways. */
internal class HudStripeView(context: Context) : View(context) {
    private val red = Paint().apply {
        style = Paint.Style.FILL
        color = HudPalette.RED_DARK
    }
    private val path = Path()
    private var phase = 0f

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    fun tick(dtMs: Long) {
        phase += dtMs * 0.012f * resources.displayMetrics.density
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val sw = hudDp(9f)
        canvas.drawColor(0xFF0B0505.toInt())
        var x = -h - (phase % (sw * 2f))
        while (x < w + h) {
            path.reset()
            path.moveTo(x, h)
            path.lineTo(x + sw, h)
            path.lineTo(x + sw + h, 0f)
            path.lineTo(x + h, 0f)
            path.close()
            canvas.drawPath(path, red)
            x += sw * 2f
        }
    }
}

/** "BUILD x.y.z" on the left, blinking dot + status text on the right. */
internal class HudStatusRowView(context: Context, private val leftText: String) : View(context) {
    private var rightText = "SYSTEM READY"
    private var ready = true
    private val leftPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = HudMono
        color = HudPalette.GRAY
        textSize = hudSp(11f)
    }
    private val rightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = HudMonoBold
        color = HudPalette.WHITE
        textSize = hudSp(11f)
        textAlign = Paint.Align.RIGHT
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = HudPalette.RED }
    private var t = 0f
    private var acc = 0f

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    fun setStatus(text: String, ready: Boolean) {
        rightText = text
        this.ready = ready
        invalidate()
    }

    fun tick(dtMs: Long) {
        t += dtMs
        acc += dtMs
        if (acc >= 33f) {
            acc = 0f
            invalidate()
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(
            resolveSize(hudDpi(240f), widthMeasureSpec),
            resolveSize(hudDpi(22f), heightMeasureSpec),
        )
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val fm = leftPaint.fontMetrics
        val base = h / 2f - (fm.ascent + fm.descent) / 2f
        canvas.drawText(leftText, 0f, base, leftPaint)
        rightPaint.color = if (ready) HudPalette.WHITE else HudPalette.RED_HOT
        canvas.drawText(rightText, w, base, rightPaint)
        val tw = rightPaint.measureText(rightText)
        dotPaint.color = if (ready) HudPalette.RED else HudPalette.GRAY_DIM
        dotPaint.alpha = if (ready) {
            (80 + 175 * (0.5f + 0.5f * sin(t / 260f))).toInt().coerceIn(0, 255)
        } else {
            255
        }
        canvas.drawCircle(w - tw - hudDp(11f), h / 2f, hudDp(4f), dotPaint)
    }
}

/** The angular HUD button: chamfered frame, pulsing outline, dark-red fill while pressed. */
internal class HudButtonView(
    context: Context,
    text: String,
    private val baseSp: Float = 14f,
    private val tag: String? = null,
    private val pulseOffset: Float = 0f,
    chamferDp: Float = 10f,
    strokeDp: Float = 1.7f,
    tickDp: Float = 9f,
) : View(context) {
    private val frame = HudFrameDrawable(
        hudDp(chamferDp), hudDp(strokeDp), HudPalette.RED_TAG, 0xFF120303.toInt(), hudDp(tickDp),
    )
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = HudMonoBold
        textAlign = Paint.Align.CENTER
        color = HudPalette.WHITE
    }
    private val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = HudMono
        color = HudPalette.GRAY_DIM
        textSize = hudSp(10f)
    }
    private var pressedNow = false
    private var t = 0f
    private var acc = 0f

    var label: String = text
        set(value) {
            field = value
            contentDescription = value
            fitText()
            invalidate()
        }

    init {
        isClickable = true
        isFocusable = true
        contentDescription = text
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(
            resolveSize(hudDpi(240f), widthMeasureSpec),
            resolveSize(hudDpi(44f), heightMeasureSpec),
        )
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        frame.setBounds(0, 0, w, h)
        fitText()
    }

    private fun fitText() {
        if (width <= 0) return
        var size = hudSp(baseSp)
        textPaint.textSize = size
        val measured = textPaint.measureText(label)
        val reserve = if (tag != null) hudDp(46f) else width * 0.09f
        val maxW = width - 2f * reserve
        if (measured > maxW && measured > 0f) {
            size *= maxW / measured
            textPaint.textSize = size
        }
    }

    fun tick(dtMs: Long) {
        t += dtMs
        acc += dtMs
        if (acc < 33f) return
        acc = 0f
        frame.setPulse(0.5f + 0.5f * sin(t / 420f + pulseOffset))
        invalidate() // the frame drawable has no callback, so the button asks for the redraw itself
    }

    override fun onDraw(canvas: Canvas) {
        frame.setFill(if (pressedNow) 0xFF8A0A0A.toInt() else 0xFF120303.toInt())
        frame.draw(canvas)
        val fm = textPaint.fontMetrics
        val baseline = height / 2f - (fm.ascent + fm.descent) / 2f
        if (tag != null) {
            val tfm = tagPaint.fontMetrics
            canvas.drawText(tag, hudDp(16f), height / 2f - (tfm.ascent + tfm.descent) / 2f, tagPaint)
        }
        canvas.drawText(label, width / 2f, baseline, textPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                pressedNow = true
                invalidate()
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val inside = event.x >= 0f && event.x <= width && event.y >= 0f && event.y <= height
                if (inside != pressedNow) {
                    pressedNow = inside
                    invalidate()
                }
                return true
            }
            MotionEvent.ACTION_UP -> {
                val wasPressed = pressedNow
                pressedNow = false
                invalidate()
                if (wasPressed) performClick()
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                pressedNow = false
                invalidate()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}

internal enum class HudLineStyle { INFO, OK, WARN, ERROR }

/**
 * Monospace terminal drawn on a Canvas. Lines are typed out character by character and the
 * newest lines stay at the bottom.
 */
internal class HudTerminalView(context: Context, private val title: String) : View(context) {
    private class Line(val text: String, val style: HudLineStyle) {
        var shown = 0
    }

    private class Row(val text: String, val style: HudLineStyle, val first: Boolean)

    var charsPerSecond = 55f

    private val lines = ArrayList<Line>()
    private val pending = ArrayList<Line>()
    private var current: Line? = null
    private var budgetMs = 0f
    private var gapMs = 0f
    private var cursorMs = 0f
    private var cursorOn = true
    private val rows = ArrayList<Row>()

    private val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = HudMono
        textSize = hudSp(11.5f)
    }
    private val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = HudMonoBold
        textSize = hudSp(11.5f)
    }
    private val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = HudMono
        textSize = hudSp(9f)
        color = HudPalette.RED_DARK
    }
    private val fill = Paint().apply { style = Paint.Style.FILL }

    init {
        background = HudFrameDrawable(hudDp(12f), hudDp(1.6f), HudPalette.RED_DARK, HudPalette.PANEL, hudDp(12f))
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    fun print(text: String, style: HudLineStyle = HudLineStyle.INFO) {
        pending.add(Line(text, style))
    }

    fun tick(dtMs: Long) {
        val dt = dtMs.coerceIn(0L, 100L).toFloat()
        cursorMs += dt
        if (cursorMs >= 480f) {
            cursorMs = 0f
            cursorOn = !cursorOn
        }
        var remaining = dt
        val perChar = 1000f / charsPerSecond.coerceAtLeast(5f)
        val lineGap = (perChar * 2.2f).coerceIn(15f, 140f)
        while (remaining > 0f) {
            val cur = current
            if (cur == null) {
                if (pending.isEmpty()) break
                if (gapMs > 0f) {
                    val used = minOf(gapMs, remaining)
                    gapMs -= used
                    remaining -= used
                    if (gapMs > 0f) break
                }
                val next = pending.removeAt(0)
                lines.add(next)
                current = next
                budgetMs = 0f
                if (lines.size > 160) lines.subList(0, lines.size - 120).clear()
                continue
            }
            budgetMs += remaining
            remaining = 0f
            while (budgetMs >= perChar && cur.shown < cur.text.length) {
                cur.shown++
                budgetMs -= perChar
            }
            if (cur.shown >= cur.text.length) {
                current = null
                gapMs = lineGap
                remaining = budgetMs
                budgetMs = 0f
            }
        }
        invalidate()
    }

    private fun tagColor(s: HudLineStyle): Int = when (s) {
        HudLineStyle.INFO -> HudPalette.RED_TAG
        HudLineStyle.OK -> HudPalette.WHITE
        HudLineStyle.WARN -> HudPalette.WARN
        HudLineStyle.ERROR -> HudPalette.RED
    }

    private fun bodyColor(s: HudLineStyle): Int = when (s) {
        HudLineStyle.INFO -> HudPalette.GRAY
        HudLineStyle.OK -> HudPalette.WHITE
        HudLineStyle.WARN -> 0xFFFF9A6B.toInt()
        HudLineStyle.ERROR -> HudPalette.RED_HOT
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val padX = hudDp(12f)
        val top = hudDp(22f)
        val bottom = hudDp(8f)

        canvas.drawText(title, padX, hudDp(15f), titlePaint)
        fill.color = HudPalette.RED_DARK
        for (i in 0 until 3) {
            val cx = w - padX - hudDp(4f) - i * hudDp(10f)
            canvas.drawRect(cx - hudDp(3f), hudDp(9f), cx + hudDp(3f), hudDp(15f), fill)
        }

        val fm = bodyPaint.fontMetrics
        val lineH = bodyPaint.fontSpacing
        val charW = bodyPaint.measureText("M")
        val cols = max(10, ((w - 2f * padX) / charW).toInt())
        val maxRows = max(1, ((h - top - bottom) / lineH).toInt())

        buildRows(cols, maxRows)

        val n = rows.size
        for (i in 0 until n) {
            val row = rows[i]
            val y = top + i * lineH - fm.ascent
            drawRow(canvas, row.text, padX, y, row, charW)
        }

        if (cursorOn) {
            val last = if (n > 0) rows[n - 1].text.length else 0
            val cx = padX + last * charW
            val cy = top + (max(n, 1) - 1) * lineH - fm.ascent
            fill.color = HudPalette.RED
            canvas.drawRect(cx + hudDp(2f), cy + fm.ascent + hudDp(2f), cx + charW, cy + fm.descent, fill)
        }
    }

    private fun drawRow(canvas: Canvas, text: String, x: Float, y: Float, row: Row, charW: Float) {
        var tagEnd = 0
        if (row.first && text.startsWith("[")) {
            val close = text.indexOf(']')
            if (close in 1 until text.length) tagEnd = close + 1
        }
        if (row.style == HudLineStyle.ERROR) {
            tagPaint.color = bodyColor(row.style)
            canvas.drawText(text, 0, text.length, x, y, tagPaint)
            return
        }
        if (tagEnd > 0) {
            tagPaint.color = tagColor(row.style)
            canvas.drawText(text, 0, tagEnd, x, y, tagPaint)
        }
        bodyPaint.color = bodyColor(row.style)
        canvas.drawText(text, tagEnd, text.length, x + tagEnd * charW, y, bodyPaint)
    }

    /** Collects the last [maxRows] visual rows (word-less wrap at [cols] characters). */
    private fun buildRows(cols: Int, maxRows: Int) {
        rows.clear()
        val indent = "  "
        val tail = ArrayList<Row>()
        var i = lines.size - 1
        while (i >= 0 && tail.size < maxRows) {
            val ln = lines[i]
            val txt = ln.text.substring(0, ln.shown)
            val chunks = ArrayList<String>()
            if (txt.length <= cols) {
                chunks.add(txt)
            } else {
                chunks.add(txt.substring(0, cols))
                var pos = cols
                val cw = max(4, cols - indent.length)
                while (pos < txt.length) {
                    chunks.add(indent + txt.substring(pos, minOf(txt.length, pos + cw)))
                    pos += cw
                }
            }
            var k = chunks.size - 1
            while (k >= 0 && tail.size < maxRows) {
                tail.add(Row(chunks[k], ln.style, k == 0))
                k--
            }
            i--
        }
        for (j in tail.indices.reversed()) rows.add(tail[j])
    }
}
