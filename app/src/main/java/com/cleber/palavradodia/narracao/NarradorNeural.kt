package com.cleber.palavradodia.narracao

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.PlaybackParams
import com.cleber.palavradodia.domain.SegmentoFala
import com.k2fsa.sherpa.onnx.OfflineTts
import com.k2fsa.sherpa.onnx.OfflineTtsConfig
import com.k2fsa.sherpa.onnx.OfflineTtsModelConfig
import com.k2fsa.sherpa.onnx.OfflineTtsVitsModelConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Voz neural offline (Piper/VITS via sherpa-onnx), com a voz em assets/voz.
 * Gera a frase seguinte enquanto a atual toca, para nao haver espera entre frases.
 */
class NarradorNeural(private val context: Context) : Narrador {

    private var tts: OfflineTts? = null
    @Volatile private var trilha: AudioTrack? = null
    private var nomeVoz = "?"

    override val descricao: String get() = "neural: $nomeVoz"

    override suspend fun preparar(): Boolean = withContext(Dispatchers.Default) {
        if (tts != null) return@withContext true
        try {
            val assets = context.assets
            nomeVoz = InfoVoz.ler(context)?.id ?: error("voz/nome.txt ausente")
            val pastaEspeak = copiarEspeak()
            val config = OfflineTtsConfig(
                model = OfflineTtsModelConfig(
                    vits = OfflineTtsVitsModelConfig(
                        model = "voz/voz.onnx",
                        tokens = "voz/tokens.txt",
                        dataDir = pastaEspeak.absolutePath,
                        lengthScale = ESCALA_DURACAO,
                        noiseScale = VARIACAO_MELODIA,
                        noiseScaleW = VARIACAO_RITMO
                    ),
                    numThreads = 2,
                    provider = "cpu"
                )
            )
            tts = OfflineTts(assetManager = assets, config = config)
            true
        } catch (e: Throwable) { // inclui UnsatisfiedLinkError (biblioteca nativa ausente)
            false
        }
    }

    override suspend fun falar(segmentos: List<SegmentoFala>, aoIniciar: (Int) -> Unit) {
        val motor = tts ?: error("Narrador neural nao preparado")
        val taxa = motor.sampleRate()
        val faixa = criarTrilha(taxa)
        trilha = faixa
        try {
            faixa.play()
            coroutineScope {
                val prontos = Channel<Pair<Int, FloatArray>>(capacity = 1)
                // produtor: gera a proxima frase enquanto a anterior toca
                launch(Dispatchers.Default) {
                    segmentos.forEachIndexed { i, s ->
                        ensureActive()
                        // o motor nao aceita duas geracoes ao mesmo tempo (ex.: tocar de novo logo apos parar)
                        val inicio = android.os.SystemClock.elapsedRealtime()
                        val audio = synchronized(motor) { motor.generate(text = s.texto, sid = 0, speed = 1.0f) }
                        val gastoMs = android.os.SystemClock.elapsedRealtime() - inicio
                        val duracaoMs = audio.samples.size * 1000L / taxa
                        android.util.Log.d("Narracao", "frase $i: gerada em $gastoMs ms para $duracaoMs ms de fala")
                        prontos.send(i to (audio.samples + FloatArray(taxa * s.pausaDepoisMs / 1000)))
                    }
                    prontos.close()
                }
                withContext(Dispatchers.IO) {
                    var escritos = 0L
                    for ((i, amostras) in prontos) {
                        ensureActive()
                        aoIniciar(i)
                        faixa.write(amostras, 0, amostras.size, AudioTrack.WRITE_BLOCKING)
                        escritos += amostras.size
                    }
                    // espera o fim do que ja foi enviado ao alto-falante
                    while (faixa.playState == AudioTrack.PLAYSTATE_PLAYING && faixa.playbackHeadPosition < escritos) {
                        ensureActive()
                        delay(50)
                    }
                }
            }
        } finally {
            trilha = null
            runCatching { faixa.pause(); faixa.flush(); faixa.stop() }
            faixa.release()
        }
    }

    override fun parar() {
        // pause+flush descartam o que falta; stop libera uma escrita bloqueada
        trilha?.let { runCatching { it.pause(); it.flush(); it.stop() } }
    }

    override fun liberar() {
        parar()
        tts?.release()
        tts = null
    }

    private fun criarTrilha(taxa: Int): AudioTrack {
        val formato = AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_FLOAT)
            .setSampleRate(taxa)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()
        val minimo = AudioTrack.getMinBufferSize(taxa, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_FLOAT)
        return AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(formato)
            .setBufferSizeInBytes(maxOf(minimo, taxa * 4 / 2)) // ~0,5 s de folga
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
            .also { faixa ->
                // voz um pouco mais grave sem mudar a velocidade; se o aparelho recusar, fica o tom original
                runCatching { faixa.playbackParams = PlaybackParams().setPitch(TOM).setSpeed(1f) }
                    .onFailure { android.util.Log.w("Narracao", "tom nao aplicado: $it") }
                    .onSuccess { android.util.Log.d("Narracao", "tom aplicado: ${faixa.playbackParams.pitch}") }
            }
    }

    /**
     * O espeak-ng (pronuncia) precisa de uma pasta de verdade: copia de assets/voz/espeak-ng-data
     * para o armazenamento interno uma unica vez (refaz se a voz mudar).
     */
    private fun copiarEspeak(): File {
        val destino = File(context.filesDir, "espeak-ng-data")
        val marca = File(destino, ".copiado-$nomeVoz")
        if (marca.exists()) return destino
        destino.deleteRecursively()
        copiarPasta("voz/espeak-ng-data", destino)
        marca.writeText("ok")
        return destino
    }

    private fun copiarPasta(origem: String, destino: File) {
        val itens = context.assets.list(origem).orEmpty()
        if (itens.isEmpty()) { // e um arquivo
            destino.parentFile?.mkdirs()
            context.assets.open(origem).use { entrada -> destino.outputStream().use { entrada.copyTo(it) } }
            return
        }
        destino.mkdirs()
        itens.forEach { copiarPasta("$origem/$it", File(destino, it)) }
    }

    companion object {
        /** > 1 deixa a fala um pouco mais lenta e calma (1.0 = ritmo original da voz). */
        const val ESCALA_DURACAO = 1.1f

        // Opcao "5" aprovada de ouvido pelo Cleber em 06/12/2026: entonacao calma e 5% mais grave.
        /** Quanto a melodia da fala varia (padrao da voz 0.667; menor = mais calma e estavel). */
        const val VARIACAO_MELODIA = 0.5f
        /** Quanto o ritmo das silabas varia (padrao da voz 0.8). */
        const val VARIACAO_RITMO = 0.6f
        /** Tom da voz (1.0 = original; 0.95 = 5% mais grave), aplicado no AudioTrack. */
        const val TOM = 0.95f
    }
}
