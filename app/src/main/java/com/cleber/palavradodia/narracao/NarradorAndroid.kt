package com.cleber.palavradodia.narracao

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.cleber.palavradodia.domain.SegmentoFala
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.Locale
import kotlin.coroutines.resume

/**
 * Reserva: o leitor de voz do proprio Android (TextToSpeech), com a melhor voz pt-BR instalada,
 * ritmo um pouco mais calmo e as mesmas pausas do roteiro.
 */
class NarradorAndroid(private val context: Context) : Narrador {

    private var tts: TextToSpeech? = null
    private var nomeVoz = "?"

    override val descricao: String get() = "android: $nomeVoz"

    override suspend fun preparar(): Boolean {
        if (tts != null) return true
        val motor: TextToSpeech = suspendCancellableCoroutine<TextToSpeech?> { cont ->
            var criado: TextToSpeech? = null
            criado = TextToSpeech(context.applicationContext) { status ->
                if (cont.isActive) cont.resume(if (status == TextToSpeech.SUCCESS) criado else null)
            }
            cont.invokeOnCancellation { criado.shutdown() }
        } ?: return false

        val ptBr = Locale.Builder().setLanguage("pt").setRegion("BR").build()
        val idioma = motor.setLanguage(ptBr)
        if (idioma == TextToSpeech.LANG_MISSING_DATA || idioma == TextToSpeech.LANG_NOT_SUPPORTED) {
            motor.shutdown()
            return false
        }
        melhorVoz(motor, ptBr)?.let {
            motor.voice = it
            nomeVoz = it.name
        }
        motor.setSpeechRate(RITMO)
        tts = motor
        return true
    }

    /** Prefere vozes pt-BR instaladas (sem internet) e de maior qualidade. */
    private fun melhorVoz(motor: TextToSpeech, ptBr: Locale): Voice? =
        runCatching {
            motor.voices.orEmpty()
                .filter { it.locale.language == ptBr.language && it.locale.country == ptBr.country }
                .filter { !it.isNetworkConnectionRequired }
                .filter { TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED !in it.features.orEmpty() }
                .maxWithOrNull(compareBy<Voice> { it.quality }.thenBy { -it.latency })
        }.getOrNull()

    override suspend fun falar(segmentos: List<SegmentoFala>, aoIniciar: (Int) -> Unit) {
        val motor = tts ?: error("Narrador Android nao preparado")
        if (segmentos.isEmpty()) return
        val fim = CompletableDeferred<Unit>()
        motor.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(id: String) {
                if (id.startsWith("s")) aoIniciar(id.drop(1).toInt())
            }
            override fun onDone(id: String) {
                if (id == "fim") fim.complete(Unit)
            }
            @Deprecated("Deprecated in Java")
            override fun onError(id: String) {
                fim.completeExceptionally(IllegalStateException("Erro na fala: $id"))
            }
            override fun onStop(id: String, interrupted: Boolean) {
                fim.complete(Unit)
            }
        })
        segmentos.forEachIndexed { i, s ->
            motor.speak(s.texto, TextToSpeech.QUEUE_ADD, null, "s$i")
            if (s.pausaDepoisMs > 0) motor.playSilentUtterance(s.pausaDepoisMs.toLong(), TextToSpeech.QUEUE_ADD, "p$i")
        }
        motor.playSilentUtterance(1, TextToSpeech.QUEUE_ADD, "fim")
        try {
            fim.await()
        } finally {
            motor.stop()
        }
    }

    override fun parar() {
        tts?.stop()
    }

    override fun liberar() {
        tts?.shutdown()
        tts = null
    }

    companion object {
        /** Um pouco abaixo de 1.0: leitura mais calma. */
        const val RITMO = 0.92f
    }
}
