package org3.sport.timemarker.v1

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import java.util.concurrent.ConcurrentHashMap

class Sounds(context: Context) {
    private val ready = ConcurrentHashMap.newKeySet<Int>()
    private val pool: SoundPool = SoundPool.Builder()
        .setMaxStreams(2)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()
        .apply { setOnLoadCompleteListener { _, id, status -> if (status == 0) ready += id } }

    private val pin = pool.load(context, R.raw.pin, 1)
    private val tick = pool.load(context, R.raw.tick, 1)

    fun playPin() {
        if (pin in ready) pool.play(pin, 1f, 1f, 1, 0, 1f)
    }

    fun playTick() {
        if (tick in ready) pool.play(tick, 0.25f, 0.25f, 1, 0, 1f)
    }

    fun release() = pool.release()
}
