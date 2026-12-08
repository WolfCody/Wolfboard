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
import android.util.TypedValue
import android.view.Choreographer
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import dev.patrickgold.dzekiwolf.app.pet.WolfCompanionView

internal enum class HellWolfHomeDestination {
    LANGUAGES,
    THEMES,
    KEYBOARD,
    SMARTBAR,
    TRANSLATOR,
    TYPING,
    GESTURES,
    CLIPBOARD,
    EMOJI,
    EXTENSIONS,
    OTHER,
    ABOUT,
}

internal data class HellWolfModule(val title: String, val destination: HellWolfHomeDestination)

/**
 * The WolfBoard settings home, built the same way as the wolfmeji control screen: one animated
 * HUD page (backdrop, stripe, title with red glow, status row, live wolf, terminal log, buttons).
 * A single Choreographer loop drives every animation and only runs while the screen is visible.
 */
internal class HellWolfHomeView(
    context: Context,
    buildLabel: String,
    modules: List<HellWolfModule>,
    private val onModule: (HellWolfHomeDestination) -> Unit,
    private val onEnableIme: () -> Unit,
    private val onSelectIme: () -> Unit,
) : LinearLayout(context) {

    private val backdrop = HudBackdrop(context)
    private val stripe = HudStripeView(context)
    private val title = TextView(context).apply {
        text = "DZW // WOLFBOARD"
        typeface = HudMonoBold
        setTextColor(HudPalette.WHITE)
        maxLines = 1
        includeFontPadding = false
        setShadowLayer(hudDp(12f), 0f, 0f, HudPalette.RED)
        setAutoSizeTextTypeUniformWithConfiguration(14, 26, 1, TypedValue.COMPLEX_UNIT_SP)
    }
    private val subtitle = TextView(context).apply {
        text = "KEYBOARD SYSTEM CONTROL TERMINAL"
        typeface = HudMono
        setTextColor(HudPalette.GRAY)
        maxLines = 1
        includeFontPadding = false
        letterSpacing = 0.06f
        setAutoSizeTextTypeUniformWithConfiguration(9, 12, 1, TypedValue.COMPLEX_UNIT_SP)
    }
    private val status = HudStatusRowView(context, "BUILD $buildLabel")
    private val rule = android.view.View(context).apply { setBackgroundColor(HudPalette.RED_DARK) }
    private val action = HudButtonView(
        context, text = "", baseSp = 15f, chamferDp = 13f, strokeDp = 2.2f, tickDp = 14f,
    )
    private val jackCard = WolfCompanionView(context)
    private val terminal = HudTerminalView(context, "TTY0 // WOLFBOARD")
    private val moduleHeader = TextView(context).apply {
        text = "SETTINGS // SELECT MODULE"
        typeface = HudMonoBold
        setTextColor(HudPalette.GRAY)
        textSize = 12f
        letterSpacing = 0.08f
        includeFontPadding = false
    }
    private val buttons = ArrayList<HudButtonView>()

    private var imeEnabled = false
    private var imeSelected = false
    private var stateKnown = false
    private var running = false
    private var lastNanos = 0L

    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!running) return
            val dt = if (lastNanos == 0L) {
                16L
            } else {
                ((frameTimeNanos - lastNanos) / 1_000_000L).coerceIn(0L, 50L)
            }
            lastNanos = frameTimeNanos
            onFrame(dt)
            if (running) Choreographer.getInstance().postFrameCallback(this)
        }
    }

    init {
        orientation = VERTICAL
        setWillNotDraw(false)
        setBackgroundColor(HudPalette.BG)
        setPadding(hudDpi(14f), hudDpi(10f), hudDpi(14f), hudDpi(14f))

        addView(stripe, row(hudDpi(8f), 0))
        addView(title, row(ViewGroup.LayoutParams.WRAP_CONTENT, hudDpi(14f)))
        addView(subtitle, row(ViewGroup.LayoutParams.WRAP_CONTENT, hudDpi(4f)))
        addView(status, row(hudDpi(22f), hudDpi(8f)))
        addView(rule, row(hudDpi(1.5f), hudDpi(6f)))
        action.visibility = GONE
        addView(action, row(hudDpi(60f), hudDpi(12f)))
        addView(jackCard, row(hudDpi(150f), hudDpi(12f)))
        addView(terminal, row(hudDpi(78f), hudDpi(8f)))
        addView(moduleHeader, row(ViewGroup.LayoutParams.WRAP_CONTENT, hudDpi(14f)))

        modules.forEachIndexed { index, module ->
            val button = HudButtonView(
                context,
                text = "[ ${module.title.uppercase()} ]",
                baseSp = 13f,
                tag = "%02d".format(index + 1),
                pulseOffset = index * 0.7f,
            )
            button.setOnClickListener { onModule(module.destination) }
            buttons.add(button)
            addView(button, row(hudDpi(40f), hudDpi(5f)))
        }
        action.setOnClickListener { if (!imeEnabled) onEnableIme() else onSelectIme() }

        terminal.print("[BOOT] INITIALIZING WOLFBOARD...")
        terminal.print("[BOOT] LOADING KEYBOARD CORE...")
        terminal.print("[BOOT] PAW SOUND BANK: STANDBY")
    }

    private fun row(height: Int, topMargin: Int): LayoutParams =
        LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height).apply { this.topMargin = topMargin }

    /** Called by Compose on every recomposition; only reacts when the keyboard state changed. */
    fun setImeState(enabled: Boolean, selected: Boolean) {
        if (stateKnown && enabled == imeEnabled && selected == imeSelected) return
        stateKnown = true
        imeEnabled = enabled
        imeSelected = selected
        when {
            !enabled -> {
                status.setStatus("IME NOT ENABLED", false)
                action.label = "[ ENABLE WOLFBOARD ]"
                action.visibility = VISIBLE
                terminal.print("[WARN] INPUT METHOD IS NOT ENABLED", HudLineStyle.WARN)
            }
            !selected -> {
                status.setStatus("IME NOT SELECTED", false)
                action.label = "[ SELECT WOLFBOARD ]"
                action.visibility = VISIBLE
                terminal.print("[WARN] CHOOSE WOLFBOARD AS THE ACTIVE KEYBOARD", HudLineStyle.WARN)
            }
            else -> {
                status.setStatus("SYSTEM READY", true)
                action.visibility = GONE
                terminal.print("[READY] WAITING FOR INPUT...", HudLineStyle.OK)
            }
        }
    }

    private fun onFrame(dt: Long) {
        if (backdrop.tick(dt)) invalidate()
        stripe.tick(dt)
        status.tick(dt)
        jackCard.tick(dt)
        terminal.tick(dt)
        action.tick(dt)
        for (button in buttons) button.tick(dt)
    }

    private fun startLoop() {
        if (running || !isAttachedToWindow || windowVisibility != VISIBLE) return
        running = true
        lastNanos = 0L
        Choreographer.getInstance().postFrameCallback(frameCallback)
    }

    private fun stopLoop() {
        running = false
        Choreographer.getInstance().removeFrameCallback(frameCallback)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        startLoop()
    }

    override fun onDetachedFromWindow() {
        stopLoop()
        super.onDetachedFromWindow()
    }

    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        if (visibility == VISIBLE) startLoop() else stopLoop()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        backdrop.resize(w, h)
    }

    override fun onDraw(canvas: Canvas) {
        backdrop.draw(canvas, width.toFloat(), height.toFloat())
        super.onDraw(canvas)
    }
}
