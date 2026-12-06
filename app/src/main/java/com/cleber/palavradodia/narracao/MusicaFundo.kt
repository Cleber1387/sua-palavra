package com.cleber.palavradodia.narracao

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import com.cleber.palavradodia.R

/**
 * Musica de fundo opcional, bem baixinha, que toca junto com a narracao.
 * Entra e sai com fade para nao assustar; repete sem emenda (res/raw/musica_fundo.ogg,
 * composta por scripts/gerar_musica_fundo.py).
 */
object MusicaFundo {

    private const val VOLUME = 0.16f
    private const val PASSOS = 20
    private const val PASSO_MS = 60L

    private val principal = Handler(Looper.getMainLooper())
    private var player: MediaPlayer? = null
    private var volume = 0f

    fun tocar(context: Context) {
        principal.removeCallbacksAndMessages(null)
        val atual = player ?: MediaPlayer.create(context.applicationContext, R.raw.musica_fundo)?.apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            isLooping = true
            volume = 0f
            setVolume(0f, 0f)
        }.also { player = it } ?: return
        if (!atual.isPlaying) atual.start()
        fade(alvo = VOLUME, aoTerminar = null)
    }

    fun parar() {
        principal.removeCallbacksAndMessages(null)
        if (player == null) return
        fade(alvo = 0f) { liberar() }
    }

    private fun fade(alvo: Float, aoTerminar: (() -> Unit)?) {
        val inicio = volume
        for (i in 1..PASSOS) {
            principal.postDelayed({
                volume = inicio + (alvo - inicio) * i / PASSOS
                player?.setVolume(volume, volume)
                if (i == PASSOS) aoTerminar?.invoke()
            }, i * PASSO_MS)
        }
    }

    private fun liberar() {
        player?.runCatching { stop(); release() }
        player = null
        volume = 0f
    }
}
