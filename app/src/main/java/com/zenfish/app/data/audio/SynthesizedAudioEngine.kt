package com.zenfish.app.data.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import com.zenfish.app.domain.model.AmbientSound
import com.zenfish.app.domain.model.SoundTimbre
import com.zenfish.app.domain.service.SoundEngine
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

private const val LOG_TAG = "SynthesizedAudio"
private const val MIX_FRAME_COUNT = 512

/**
 * Low-latency single-[AudioTrack] software mixer playing synthesized wooden fish tones
 * and continuous ambient soundscapes with zero external audio asset dependencies.
 */
class SynthesizedAudioEngine : SoundEngine {

    private val timbreBank: Map<SoundTimbre, ShortArray> = WaveformSynthesizer.buildTimbreBank()
    private val critSparkleBuffer: ShortArray = WaveformSynthesizer.synthesizeCritSparkle()
    private val goalBellBuffer: ShortArray = WaveformSynthesizer.synthesizeGoalBell()
    private val fortuneRattleBuffer: ShortArray = WaveformSynthesizer.synthesizeFortuneRattle()

    private val mixer = SoftwareAudioMixer(WaveformSynthesizer.SAMPLE_RATE)
    private val wakeLock = ReentrantLock()
    private val wakeCondition = wakeLock.newCondition()
    private val isReleased = AtomicBoolean(false)

    @Volatile
    private var isPaused = false

    @Volatile
    private var configuredAmbient = AmbientSound.NONE

    @Volatile
    private var configuredVolume = 0.45f

    private var audioTrack: AudioTrack? = null
    private val renderThread: Thread

    init {
        renderThread = Thread(::runAudioLoop, "ZenFish-AudioMixer").apply {
            isDaemon = true
            priority = Thread.MAX_PRIORITY
            start()
        }
    }

    override fun playTap(timbre: SoundTimbre, isCrit: Boolean) {
        if (isReleased.get()) return
        val primary = timbreBank[timbre] ?: return
        mixer.enqueueVoice(primary, gain = 1.0f)
        if (isCrit) {
            mixer.enqueueVoice(critSparkleBuffer, gain = 0.7f)
        }
        signalAudioWorker()
    }

    override fun playGoalCompletionBell() {
        if (isReleased.get()) return
        mixer.enqueueVoice(goalBellBuffer, gain = 0.95f)
        signalAudioWorker()
    }

    override fun playFortuneRattle() {
        if (isReleased.get()) return
        mixer.enqueueVoice(fortuneRattleBuffer, gain = 0.9f)
        signalAudioWorker()
    }

    override fun setAmbientSound(sound: AmbientSound, volume: Float) {
        configuredAmbient = sound
        configuredVolume = volume.coerceIn(0f, 1f)
        if (!isPaused) {
            mixer.configureAmbient(configuredAmbient, configuredVolume)
        }
        signalAudioWorker()
    }

    override fun pauseAmbient() {
        isPaused = true
        mixer.configureAmbient(AmbientSound.NONE, 0f)
        pauseTrackSafely()
    }

    override fun resumeAmbient() {
        if (isReleased.get()) return
        isPaused = false
        mixer.configureAmbient(configuredAmbient, configuredVolume)
        signalAudioWorker()
    }

    override fun release() {
        if (!isReleased.compareAndSet(false, true)) return
        signalAudioWorker()
        runCatching { renderThread.join(500) }
        releaseTrackSafely()
    }

    private fun signalAudioWorker() {
        wakeLock.withLock {
            wakeCondition.signalAll()
        }
    }

    private fun runAudioLoop() {
        val chunk = ShortArray(MIX_FRAME_COUNT)
        while (!isReleased.get()) {
            if (isPaused || !mixer.hasActiveOutput()) {
                pauseTrackSafely()
                wakeLock.withLock {
                    if (!isReleased.get() && (isPaused || !mixer.hasActiveOutput())) {
                        wakeCondition.await()
                    }
                }
                continue
            }

            val track = obtainOrCreateAudioTrack()
            if (track == null) {
                isReleased.set(true)
                break
            }

            ensureTrackPlaying(track)
            mixer.mixFrames(chunk, MIX_FRAME_COUNT)
            val written = track.write(chunk, 0, MIX_FRAME_COUNT, AudioTrack.WRITE_BLOCKING)
            if (written < 0) {
                Log.w(LOG_TAG, "AudioTrack write error code=$written; resetting track")
                releaseTrackSafely()
            }
        }
        releaseTrackSafely()
    }

    private fun obtainOrCreateAudioTrack(): AudioTrack? {
        audioTrack?.let { return it }
        return try {
            val minBufferBytes = AudioTrack.getMinBufferSize(
                WaveformSynthesizer.SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(MIX_FRAME_COUNT * 4)

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(WaveformSynthesizer.SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBufferBytes)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            audioTrack = track
            track
        } catch (exception: UnsupportedOperationException) {
            Log.w(LOG_TAG, "AudioTrack unavailable on this device", exception)
            null
        } catch (exception: IllegalArgumentException) {
            Log.w(LOG_TAG, "Invalid AudioTrack configuration", exception)
            null
        }
    }

    private fun ensureTrackPlaying(track: AudioTrack) {
        if (track.playState != AudioTrack.PLAYSTATE_PLAYING) {
            try {
                track.play()
            } catch (exception: IllegalStateException) {
                Log.w(LOG_TAG, "Unable to start AudioTrack playback", exception)
            }
        }
    }

    private fun pauseTrackSafely() {
        val track = audioTrack ?: return
        try {
            if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                track.pause()
                track.flush()
            }
        } catch (exception: IllegalStateException) {
            Log.w(LOG_TAG, "Error pausing AudioTrack", exception)
        }
    }

    private fun releaseTrackSafely() {
        val track = audioTrack ?: return
        audioTrack = null
        try {
            if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                track.stop()
            }
            track.release()
        } catch (exception: IllegalStateException) {
            Log.w(LOG_TAG, "Error releasing AudioTrack", exception)
        }
    }
}
