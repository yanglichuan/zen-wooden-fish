package com.zenfish.app.data.haptics

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import com.zenfish.app.domain.model.HapticStrength
import com.zenfish.app.domain.service.HapticEngine
import com.zenfish.app.domain.service.HapticPulseType

private const val LOG_TAG = "AndroidHapticEngine"

/**
 * Platform [HapticEngine] backed by [Vibrator] / [VibratorManager] for crisp tactile strikes.
 */
class AndroidHapticEngine(context: Context) : HapticEngine {

    private val vibrator: Vibrator? = resolveVibrator(context.applicationContext)

    override fun performPulse(
        pulseType: HapticPulseType,
        isEnabled: Boolean,
        strength: HapticStrength
    ) {
        if (!isEnabled || strength == HapticStrength.OFF) return
        val activeVibrator = vibrator ?: return
        if (!activeVibrator.hasVibrator()) return

        val (durationMs, baseAmplitude) = resolveProfile(pulseType, strength)
        try {
            val effect = VibrationEffect.createOneShot(durationMs, baseAmplitude)
            activeVibrator.vibrate(effect)
        } catch (exception: SecurityException) {
            Log.w(LOG_TAG, "Missing VIBRATE permission", exception)
        } catch (exception: IllegalArgumentException) {
            Log.w(LOG_TAG, "Invalid vibration parameters", exception)
        }
    }

    private fun resolveProfile(
        pulseType: HapticPulseType,
        strength: HapticStrength
    ): Pair<Long, Int> {
        val strengthScale = when (strength) {
            HapticStrength.OFF -> 0f
            HapticStrength.LIGHT -> 0.45f
            HapticStrength.MEDIUM -> 0.72f
            HapticStrength.STRONG -> 1.0f
        }
        val (baseDurationMs, rawAmplitude) = when (pulseType) {
            HapticPulseType.TAP_NORMAL -> 16L to 120
            HapticPulseType.TAP_CRIT -> 32L to 210
            HapticPulseType.GOAL_COMPLETE -> 55L to 240
            HapticPulseType.FORTUNE_DRAW -> 24L to 160
        }
        val scaledAmplitude = (rawAmplitude * strengthScale).toInt().coerceIn(1, 255)
        return baseDurationMs to scaledAmplitude
    }

    @Suppress("DEPRECATION")
    private fun resolveVibrator(context: Context): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(VibratorManager::class.java)
            manager?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }
}
