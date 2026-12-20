package com.ctis487.kampuskedileri.util

import android.content.Context
import android.media.MediaPlayer

/**
 * Miyav sesi çalar. Ses dosyası: app/src/main/res/raw/meow.mp3 (küçük harf, boşluksuz).
 * Kullanım (örn. kedi kaydedilince):  MeowPlayer.play(requireContext())
 *
 * Dosya henüz eklenmediyse uygulama çökmez, ses sadece çalmaz.
 */
object MeowPlayer {

    @Suppress("DiscouragedApi")
    fun play(context: Context) {
        val appContext = context.applicationContext
        val resId = appContext.resources.getIdentifier("meow", "raw", appContext.packageName)
        if (resId == 0) return // res/raw/meow.* yok

        val player = MediaPlayer.create(appContext, resId) ?: return
        player.setOnCompletionListener { it.release() }
        player.setOnErrorListener { mp, _, _ ->
            mp.release()
            true
        }
        player.start()
    }
}
