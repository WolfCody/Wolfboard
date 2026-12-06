/*
 * Copyright (C) 2025 WolfBoard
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

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.util.Log
import java.io.File
import java.util.Collections
import kotlin.random.Random

/**
 * WolfBoard paw sounds.
 *
 * Plays the seven short WAV files from `assets/ime/sfx/` through a [SoundPool], which is the lowest-latency
 * way to play a click on Android. Letters rotate between four sounds (never the same one twice in a row),
 * space, delete and enter have their own sound.
 *
 * This class has no dependency on the rest of the keyboard on purpose: it only needs a [Context].
 * Nothing about the typed text ever reaches it, and it never logs key presses.
 */
class PawSoundBank(context: Context) {
    enum class Kind { LETTER, SPACE, DELETE, ENTER }

    private companion object {
        const val TAG = "PawSoundBank"
        const val ASSET_DIR = "ime/sfx"
        val LETTER_FILES = arrayOf("paw_a.wav", "paw_b.wav", "paw_c.wav", "paw_d.wav")
        const val SPACE_FILE = "paw_space.wav"
        const val DELETE_FILE = "paw_delete.wav"
        const val ENTER_FILE = "paw_enter.wav"
        const val MAX_STREAMS = 6
    }

    private val appContext: Context = context.applicationContext ?: context

    private var pool: SoundPool? = null
    private var failed = false

    /** Sample ids the pool reported as fully decoded. The load callback may arrive on another thread. */
    private val readyIds: MutableSet<Int> = Collections.synchronizedSet(HashSet<Int>())

    private var letterIds = IntArray(0)
    private var spaceId = 0
    private var deleteId = 0
    private var enterId = 0
    private var lastLetter = -1

    /**
     * Creates the pool and starts decoding the files in the background. Cheap and safe to call repeatedly:
     * it does nothing once the pool exists (or after a failed attempt).
     */
    fun warmUp() {
        if (pool != null || failed) return
        var newPool: SoundPool? = null
        try {
            val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val created = SoundPool.Builder()
                .setMaxStreams(MAX_STREAMS)
                .setAudioAttributes(attributes)
                .build()
            newPool = created
            created.setOnLoadCompleteListener { _, sampleId, status ->
                if (status == 0) {
                    readyIds.add(sampleId)
                } else {
                    Log.w(TAG, "sample $sampleId failed to load (status $status)")
                }
            }
            letterIds = IntArray(LETTER_FILES.size) { i -> load(created, LETTER_FILES[i]) }
            spaceId = load(created, SPACE_FILE)
            deleteId = load(created, DELETE_FILE)
            enterId = load(created, ENTER_FILE)
            pool = created
        } catch (e: Exception) {
            Log.w(TAG, "paw sounds are not available", e)
            failed = true
            newPool?.release()
            pool = null
        }
    }

    /**
     * Plays the sound for [kind] at [volume] (0.0 to 1.0).
     *
     * @return false if no paw sound could be started (not loaded yet or unavailable), so that the caller can
     *  fall back to the plain system click.
     */
    fun play(kind: Kind, volume: Float): Boolean {
        val activePool = pool
        if (activePool == null) {
            warmUp()
            return false
        }
        val id = when (kind) {
            Kind.SPACE -> spaceId
            Kind.DELETE -> deleteId
            Kind.ENTER -> enterId
            Kind.LETTER -> nextLetterId()
        }
        if (id == 0 || !readyIds.contains(id)) return false
        val v = volume.coerceIn(0.0f, 1.0f)
        return activePool.play(id, v, v, 1, 0, 1.0f) != 0
    }

    /** Frees the native sound pool. Call when the keyboard service is destroyed. */
    fun release() {
        pool?.release()
        pool = null
        readyIds.clear()
        letterIds = IntArray(0)
        spaceId = 0
        deleteId = 0
        enterId = 0
        lastLetter = -1
    }

    /**
     * Picks one of the letter sounds that is ready, starting at a random slot and skipping the one used last,
     * so two letters in a row never sound identical (as long as at least two sounds are available).
     */
    private fun nextLetterId(): Int {
        val count = letterIds.size
        if (count == 0) return 0
        val start = Random.nextInt(count)
        var onlyChoice = 0
        for (step in 0 until count) {
            val index = (start + step) % count
            val id = letterIds[index]
            if (id == 0 || !readyIds.contains(id)) continue
            if (index != lastLetter) {
                lastLetter = index
                return id
            }
            onlyChoice = id
        }
        return onlyChoice
    }

    /** Starts loading one file and returns its sample id (0 = failed). */
    private fun load(target: SoundPool, fileName: String): Int {
        val path = "$ASSET_DIR/$fileName"
        try {
            appContext.assets.openFd(path).use { descriptor ->
                return target.load(descriptor, 1)
            }
        } catch (e: Exception) {
            // openFd() only works for uncompressed assets. Fall through to the cached-copy path below.
        }
        return try {
            val cached = File(appContext.cacheDir, "wolfboard_$fileName")
            if (!cached.exists() || cached.length() == 0L) {
                appContext.assets.open(path).use { input ->
                    cached.outputStream().use { output -> input.copyTo(output) }
                }
            }
            target.load(cached.absolutePath, 1)
        } catch (e: Exception) {
            Log.w(TAG, "cannot load $fileName", e)
            0
        }
    }
}
