package com.youssef.naghma.util

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool

/**
 * Bundled tap click sound.
 *
 * The system click (View.playSoundEffect) stays silent when the phone's
 * "touch sounds" setting is off, so v1.0.5 sounded like nothing on the
 * user's phone. This plays a short click asset (res/raw/click.wav) through
 * SoundPool at a fixed volume, independent of that setting.
 */
object ClickSound {
    private var soundPool: SoundPool? = null
    private var soundId: Int = 0
    private var loaded: Boolean = false

    fun init(context: Context) {
        if (soundPool != null) return
        val pool = SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .build()
        pool.setOnLoadCompleteListener { _, _, status ->
            loaded = status == 0
        }
        soundId = pool.load(context.applicationContext, com.youssef.naghma.R.raw.click, 1)
        soundPool = pool
    }

    fun play() {
        val pool = soundPool ?: return
        if (!loaded || soundId == 0) return
        pool.play(soundId, 1f, 1f, 1, 0, 1f)
    }
}
