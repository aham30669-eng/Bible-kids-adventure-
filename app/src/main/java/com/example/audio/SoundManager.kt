package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Synthesizes gentle peaceful harp/piano instrumental background music
 * and warm kid-friendly sound effects entirely in-memory (no external audio assets needed).
 */
class SoundManager {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var musicJob: Job? = null
    private var musicTrack: AudioTrack? = null

    @Volatile
    private var isMusicEnabled: Boolean = true

    @Volatile
    private var isSfxEnabled: Boolean = true

    @Volatile
    private var isForeground: Boolean = true

    private val sampleRate = 22050

    fun updateSettings(musicEnabled: Boolean, sfxEnabled: Boolean) {
        isMusicEnabled = musicEnabled
        isSfxEnabled = sfxEnabled
        syncMusicPlayback()
    }

    fun onResume() {
        isForeground = true
        syncMusicPlayback()
    }

    fun onPause() {
        isForeground = false
        stopMusicLoop()
    }

    fun release() {
        isForeground = false
        stopMusicLoop()
        scope.cancel()
    }

    private fun syncMusicPlayback() {
        if (isMusicEnabled && isForeground) {
            startMusicLoop()
        } else {
            stopMusicLoop()
        }
    }

    private fun startMusicLoop() {
        if (musicJob?.isActive == true) return
        musicJob = scope.launch {
            val minBuffer = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(4096)

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuffer * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            musicTrack = track
            try {
                track.play()
                // Peaceful hymn-like arpeggio progression in C Major / A minor / F Major / G Major
                val progression = listOf(
                    listOf(261.63, 329.63, 392.00, 523.25, 392.00, 329.63), // C major harp
                    listOf(220.00, 261.63, 329.63, 440.00, 329.63, 261.63), // A minor
                    listOf(174.61, 220.00, 261.63, 349.23, 261.63, 220.00), // F major
                    listOf(196.00, 246.94, 293.66, 392.00, 329.63, 293.66), // G major
                )
                val noteDurationSec = 0.62
                val noteSamples = (sampleRate * noteDurationSec).toInt()
                val pcm = ShortArray(noteSamples)

                var barIndex = 0
                while (isActive && isMusicEnabled && isForeground) {
                    val chord = progression[barIndex % progression.size]
                    for (freq in chord) {
                        if (!isActive || !isMusicEnabled || !isForeground) break
                        for (i in 0 until noteSamples) {
                            val t = i.toDouble() / sampleRate
                            // Soft harp/piano envelope: gentle attack + smooth warm decay
                            val attack = (t / 0.025).coerceAtMost(1.0)
                            val decay = exp(-2.8 * t)
                            val env = attack * decay
                            val fundamental = sin(2.0 * PI * freq * t)
                            val harmonic2 = 0.25 * sin(2.0 * PI * freq * 2.0 * t) * exp(-4.5 * t)
                            val harmonic3 = 0.08 * sin(2.0 * PI * freq * 3.0 * t) * exp(-6.0 * t)
                            val sample = (fundamental + harmonic2 + harmonic3) * env * 0.14
                            pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(
                                Short.MIN_VALUE.toInt(),
                                Short.MAX_VALUE.toInt()
                            ).toShort()
                        }
                        track.write(pcm, 0, pcm.size)
                    }
                    barIndex++
                }
            } catch (_: Throwable) {
                // Ignore transient audio device errors gracefully on emulators without audio sinks
            } finally {
                try {
                    track.stop()
                    track.release()
                } catch (_: Throwable) {
                }
                if (musicTrack === track) musicTrack = null
            }
        }
    }

    private fun stopMusicLoop() {
        musicJob?.cancel()
        musicJob = null
        try {
            musicTrack?.pause()
            musicTrack?.flush()
            musicTrack?.release()
        } catch (_: Throwable) {
        }
        musicTrack = null
    }

    fun playTap() {
        if (!isSfxEnabled) return
        playToneSequence(listOf(ToneSpec(587.33, 0.06, 0.16)))
    }

    fun playPieceSnap() {
        if (!isSfxEnabled) return
        playToneSequence(
            listOf(
                ToneSpec(523.25, 0.055, 0.18),
                ToneSpec(783.99, 0.09, 0.22),
            )
        )
    }

    fun playCorrect() {
        if (!isSfxEnabled) return
        playToneSequence(
            listOf(
                ToneSpec(523.25, 0.09, 0.22),
                ToneSpec(659.25, 0.09, 0.24),
                ToneSpec(783.99, 0.18, 0.26),
            )
        )
    }

    fun playWrong() {
        if (!isSfxEnabled) return
        playToneSequence(
            listOf(
                ToneSpec(329.63, 0.13, 0.20),
                ToneSpec(261.63, 0.22, 0.18),
            )
        )
    }

    fun playCelebration() {
        if (!isSfxEnabled) return
        scope.launch {
            try {
                // Joyful ascending harp fanfare followed by soft rhythmic clapping burst
                val fanfare = listOf(
                    ToneSpec(523.25, 0.11, 0.24),
                    ToneSpec(659.25, 0.11, 0.24),
                    ToneSpec(783.99, 0.11, 0.26),
                    ToneSpec(1046.50, 0.34, 0.28),
                )
                val samplesList = mutableListOf<Short>()
                for (tone in fanfare) {
                    val count = (sampleRate * tone.durationSec).toInt()
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        val env = (t / 0.015).coerceAtMost(1.0) * exp(-4.0 * t)
                        val wave = sin(2.0 * PI * tone.freq * t) +
                            0.3 * sin(2.0 * PI * tone.freq * 2.0 * t)
                        val v = (wave * env * tone.volume * Short.MAX_VALUE)
                            .toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        samplesList.add(v.toShort())
                    }
                }
                // Synthesized cheerful applause bursts
                val clapRng = Random(42)
                val clapDuration = (sampleRate * 0.95).toInt()
                val clapTimes = listOf(0.0, 0.08, 0.14, 0.22, 0.29, 0.37, 0.43, 0.52, 0.60, 0.69, 0.78)
                for (i in 0 until clapDuration) {
                    val t = i.toDouble() / sampleRate
                    var amp = 0.0
                    for (ct in clapTimes) {
                        val dt = t - ct
                        if (dt >= 0.0 && dt < 0.08) {
                            amp += exp(-45.0 * dt) * 0.42
                        }
                    }
                    val noise = (clapRng.nextDouble() * 2.0 - 1.0) * amp.coerceAtMost(0.45)
                    val v = (noise * Short.MAX_VALUE).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    samplesList.add(v.toShort())
                }
                writeOneShotPcm(samplesList.toShortArray())
            } catch (_: Throwable) {
            }
        }
    }

    private fun playToneSequence(tones: List<ToneSpec>) {
        scope.launch {
            try {
                val total = tones.sumOf { (sampleRate * it.durationSec).toInt() }
                val buffer = ShortArray(total)
                var offset = 0
                for (tone in tones) {
                    val count = (sampleRate * tone.durationSec).toInt()
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        val attack = (t / 0.012).coerceAtMost(1.0)
                        val decay = exp(-6.5 * t)
                        val wave = sin(2.0 * PI * tone.freq * t) +
                            0.2 * sin(2.0 * PI * tone.freq * 2.0 * t)
                        buffer[offset + i] = (wave * attack * decay * tone.volume * Short.MAX_VALUE)
                            .toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                            .toShort()
                    }
                    offset += count
                }
                writeOneShotPcm(buffer)
            } catch (_: Throwable) {
            }
        }
    }

    private fun writeOneShotPcm(pcm: ShortArray) {
        val byteLen = pcm.size * 2
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(byteLen.coerceAtLeast(2048))
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        try {
            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep(((pcm.size.toDouble() / sampleRate) * 1000).toLong() + 40L)
        } finally {
            try {
                track.stop()
                track.release()
            } catch (_: Throwable) {
            }
        }
    }

    private data class ToneSpec(val freq: Double, val durationSec: Double, val volume: Double)
}
