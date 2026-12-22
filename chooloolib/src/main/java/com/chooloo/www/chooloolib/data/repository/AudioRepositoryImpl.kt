package com.chooloo.www.chooloolib.data.repository

import android.media.AudioManager
import android.os.VibrationEffect
import android.os.Vibrator
import com.chooloo.www.chooloolib.domain.repository.AudioRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioRepositoryImpl @Inject constructor(
    private val vibrator: Vibrator,
    private val audioManager: AudioManager,
) : AudioRepository {
    // The system key click, like a keyboard: it follows the touch sounds setting and the volume.
    override suspend fun playTone(key: Char) {
        audioManager.playSoundEffect(AudioManager.FX_KEYPRESS_STANDARD)
    }

    override suspend fun vibrate() {
        vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
    }
}
