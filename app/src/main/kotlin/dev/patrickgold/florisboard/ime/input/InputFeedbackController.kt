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

package dev.patrickgold.florisboard.ime.input

import android.inputmethodservice.InputMethodService
import android.media.AudioManager
import android.provider.Settings
import androidx.compose.runtime.staticCompositionLocalOf
import dev.patrickgold.florisboard.app.FlorisPreferenceStore
import dev.patrickgold.dzekiwolf.ime.input.PawSoundBank
import dev.patrickgold.florisboard.ime.keyboard.KeyData
import dev.patrickgold.florisboard.ime.text.key.KeyCode
import dev.patrickgold.florisboard.ime.text.keyboard.TextKeyData
import org.florisboard.lib.android.systemServiceOrNull

val LocalInputFeedbackController = staticCompositionLocalOf<InputFeedbackController> { error("not init") }

/**
 * Input feedback controller is responsible to process and perform audio feedback for user interactions
 * based on the system and floris preferences.
 *
 * WolfBoard: there is NO vibration / haptic feedback of any kind. The feedback is the paw sound played by
 * [PawSoundBank] right when the finger touches the key. If the paw sounds cannot be played for some reason,
 * the plain system key click is used as a fallback.
 */
class InputFeedbackController private constructor(ims: InputMethodService) {
    companion object {
        fun new(ims: InputMethodService) = InputFeedbackController(ims)
    }

    private val prefs by FlorisPreferenceStore

    private val audioManager = ims.systemServiceOrNull(AudioManager::class)
    private val contentResolver = ims.contentResolver
    private val pawSounds = PawSoundBank(ims)

    private var systemAudioEnabled: Boolean = false

    /** Called every time the keyboard window is shown. Also makes sure the paw sounds are loaded. */
    fun updateSystemPrefsState() {
        systemAudioEnabled = systemPref(Settings.System.SOUND_EFFECTS_ENABLED)
        pawSounds.warmUp()
    }

    /** Frees the sound pool. Called when the keyboard service is destroyed. */
    fun release() {
        pawSounds.release()
    }

    fun keyPress(data: KeyData = TextKeyData.UNSPECIFIED) {
        if (prefs.inputFeedback.audioFeatKeyPress.get()) performAudioFeedback(data, 1.0)
    }

    fun keyLongPress(data: KeyData = TextKeyData.UNSPECIFIED) {
        if (prefs.inputFeedback.audioFeatKeyLongPress.get()) performAudioFeedback(data, 0.7)
    }

    fun keyRepeatedAction(data: KeyData = TextKeyData.UNSPECIFIED) {
        if (prefs.inputFeedback.audioFeatKeyRepeatedAction.get()) performAudioFeedback(data, 0.4)
    }

    fun gestureSwipe(data: KeyData = TextKeyData.UNSPECIFIED) {
        if (prefs.inputFeedback.audioFeatGestureSwipe.get()) performAudioFeedback(data, 0.7)
    }

    fun gestureMovingSwipe(data: KeyData = TextKeyData.UNSPECIFIED) {
        if (prefs.inputFeedback.audioFeatGestureMovingSwipe.get()) performAudioFeedback(data, 0.4)
    }

    private fun systemPref(id: String): Boolean {
        if (contentResolver == null) return false
        return Settings.System.getInt(contentResolver, id, 0) != 0
    }

    private fun performAudioFeedback(data: KeyData, factor: Double) {
        if (!prefs.inputFeedback.audioEnabled.get()) return
        if (prefs.inputFeedback.audioActivationMode.get() ==
            InputFeedbackActivationMode.RESPECT_SYSTEM_SETTINGS && !systemAudioEnabled) return

        val volume = ((prefs.inputFeedback.audioVolume.get() * factor) / 100.0).toFloat()
        if (volume !in 0.01f..1.0f) return

        // Played right here, on the touch-down call, without any thread hop: this is the lowest latency we can get.
        val kind = when (data.code) {
            KeyCode.DELETE -> PawSoundBank.Kind.DELETE
            KeyCode.ENTER -> PawSoundBank.Kind.ENTER
            KeyCode.SPACE -> PawSoundBank.Kind.SPACE
            else -> PawSoundBank.Kind.LETTER
        }
        if (!pawSounds.play(kind, volume)) {
            playSystemClick(data, volume)
        }
    }

    private fun playSystemClick(data: KeyData, volume: Float) {
        val manager = audioManager ?: return
        val effect = when (data.code) {
            KeyCode.DELETE -> AudioManager.FX_KEYPRESS_DELETE
            KeyCode.ENTER -> AudioManager.FX_KEYPRESS_RETURN
            KeyCode.SPACE -> AudioManager.FX_KEYPRESS_SPACEBAR
            else -> AudioManager.FX_KEYPRESS_STANDARD
        }
        manager.playSoundEffect(effect, volume)
    }
}
