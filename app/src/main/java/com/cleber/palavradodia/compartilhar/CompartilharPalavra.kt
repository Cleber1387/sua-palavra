package com.cleber.palavradodia.compartilhar

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import java.io.File
import kotlin.random.Random

/**
 * Gera uma imagem bonita do versiculo (ceu estrelado e dourado, como o app) e abre o
 * "Compartilhar" do Android. A imagem fica no cache do app; nada e enviado sem o usuario escolher.
 * So o texto biblico vai na imagem: a mensagem personalizada (com o nome) fica de fora, por privacidade.
 */
object CompartilharPalavra {

    private const val LARGURA = 1080
    private const val ALTURA_MIN = 1350 // 4:5, bom para status e feed
    private const val ALTURA_MAX = 1920 // 9:16
    private const val MARGEM = 110f

    private const val NOITE_TOPO = 0xFF060B1E.toInt()
    private const val NOITE_MEIO = 0xFF0C1638.toInt()
    private const val NOITE_HORIZONTE = 0xFF1B2558.toInt()
    private const val OURO = 0xFFE6BE5A.toInt()
    private const val OURO_CLARO = 0xFFF7DC8B.toInt()
    private const val BRANCO = 0xFFF8F6EE.toInt()
    private const val CINZA = 0xFFC8CFE8.toInt()

    fun compartilhar(context: Context, referencia: String, texto: String) {
        val arquivo = salvar(context, gerarImagem(referencia, texto))
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.arquivos", arquivo)
        val envio = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "$referencia\n\n\"$texto\"\n\n(Bíblia Livre Para Todos)")
            clipData = ClipData.newRawUri(null, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(envio, "Compartilhar a palavra").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    private fun salvar(context: Context, imagem: Bitmap): File {
        val pasta = File(context.cacheDir, "compartilhar").apply { mkdirs() }
        val arquivo = File(pasta, "sua-palavra.png")
        arquivo.outputStream().use { imagem.compress(Bitmap.CompressFormat.PNG, 100, it) }
        imagem.recycle()
        return arquivo
    }

    fun gerarImagem(referencia: String, texto: String): Bitmap {
        val larguraTexto = (LARGURA - 2 * MARGEM).toInt()
        val serifItalico = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
        val pincelVersiculo = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = BRANCO; typeface = serifItalico }

        // Diminui a letra ate caber; se nem assim couber, a imagem cresce ate 9:16.
        val reservado = 620 // estrela, referencia, ornamento e rodape
        var tamanho = 62f
        var layout: StaticLayout
        while (true) {
            pincelVersiculo.textSize = tamanho
            layout = montarLayout("“$texto”", pincelVersiculo, larguraTexto)
            if (layout.height + reservado <= ALTURA_MIN || tamanho <= 34f) break
            tamanho -= 2f
        }
        val altura = (layout.height + reservado).coerceIn(ALTURA_MIN, ALTURA_MAX)

        val imagem = Bitmap.createBitmap(LARGURA, altura, Bitmap.Config.ARGB_8888)
        val tela = Canvas(imagem)
        desenharCeu(tela, altura)
        granular(imagem)
        desenharEstrelas(tela, altura)

        val centroX = LARGURA / 2f
        val alturaConteudo = 140 + 90 + 60 + layout.height + 70 + 40
        var y = ((altura - 170 - alturaConteudo) / 2f).coerceAtLeast(90f)

        desenharEstrela(tela, centroX, y + 60f, 60f, OURO)
        y += 160f

        val pincelReferencia = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = OURO_CLARO
            textSize = 58f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        tela.drawText(referencia, centroX, y + 50f, pincelReferencia)
        y += 120f

        tela.save()
        tela.translate(MARGEM, y)
        layout.draw(tela)
        tela.restore()
        y += layout.height + 60f

        desenharOrnamento(tela, centroX, y)

        // rodape: nome do app e credito da traducao (CC BY 3.0 BR)
        val pincelApp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = OURO
            textSize = 44f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val pincelCredito = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = CINZA
            alpha = 190
            textSize = 28f
            typeface = Typeface.SANS_SERIF
            textAlign = Paint.Align.CENTER
        }
        tela.drawText("✦  Sua Palavra  ✦", centroX, altura - 110f, pincelApp)
        tela.drawText("Bíblia Livre Para Todos (BLPT)", centroX, altura - 60f, pincelCredito)
        return imagem
    }

    private fun montarLayout(texto: String, pincel: TextPaint, largura: Int): StaticLayout =
        StaticLayout.Builder.obtain(texto, 0, texto.length, pincel, largura)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(0f, 1.25f)
            .setIncludePad(false)
            .build()

    /**
     * O azul do ceu e muito escuro: de cima a baixo so mudam uns 20 tons, e sem tratamento
     * cada tom vira uma faixa visivel. Um grao fino (+-3 em cada canal, fixo pela semente)
     * mistura as faixas, como o "dither" de fotografia, e resiste melhor a compressao do WhatsApp.
     */
    private fun granular(imagem: Bitmap) {
        val largura = imagem.width
        val linha = IntArray(largura)
        val sorteio = Random(11)
        for (y in 0 until imagem.height) {
            imagem.getPixels(linha, 0, largura, 0, y, largura, 1)
            for (x in 0 until largura) {
                val p = linha[x]
                // ruido triangular (soma de dois uniformes): mais natural que o uniforme puro
                val n = sorteio.nextInt(4) + sorteio.nextInt(4) - 3
                val r = ((p shr 16) and 0xFF) + n
                val g = ((p shr 8) and 0xFF) + n
                val b = (p and 0xFF) + n
                linha[x] = (p and 0xFF000000.toInt()) or
                    (r.coerceIn(0, 255) shl 16) or (g.coerceIn(0, 255) shl 8) or b.coerceIn(0, 255)
            }
            imagem.setPixels(linha, 0, largura, 0, y, largura, 1)
        }
    }

    private fun desenharCeu(tela: Canvas, altura: Int) {
        val fundo = Paint().apply {
            isDither = true
            shader = LinearGradient(
                0f, 0f, 0f, altura.toFloat(),
                intArrayOf(NOITE_TOPO, NOITE_MEIO, NOITE_HORIZONTE),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        tela.drawRect(0f, 0f, LARGURA.toFloat(), altura.toFloat(), fundo)

        // brilho suave atras do texto
        val brilho = Paint().apply {
            isDither = true
            shader = RadialGradient(
                LARGURA / 2f, altura * 0.45f, LARGURA * 0.7f,
                intArrayOf(0x333B3A8C, 0x003B3A8C), null, Shader.TileMode.CLAMP
            )
        }
        tela.drawRect(0f, 0f, LARGURA.toFloat(), altura.toFloat(), brilho)
    }

    private fun desenharEstrelas(tela: Canvas, altura: Int) {
        // estrelas: sempre as mesmas, para a imagem ficar estavel
        val sorteio = Random(7)
        val ponto = Paint(Paint.ANTI_ALIAS_FLAG)
        repeat(140) {
            val dourada = sorteio.nextInt(6) == 0
            ponto.color = if (dourada) OURO_CLARO else BRANCO
            ponto.alpha = 60 + sorteio.nextInt(150)
            tela.drawCircle(
                sorteio.nextFloat() * LARGURA,
                sorteio.nextFloat() * altura,
                1.2f + sorteio.nextFloat() * 2.6f,
                ponto
            )
        }
    }

    /** Estrela de quatro pontas, a mesma do icone do app. */
    private fun desenharEstrela(tela: Canvas, cx: Float, cy: Float, raio: Float, cor: Int) {
        val curva = raio * 0.22f
        val caminho = Path().apply {
            moveTo(cx, cy - raio)
            quadTo(cx + curva, cy - curva, cx + raio, cy)
            quadTo(cx + curva, cy + curva, cx, cy + raio)
            quadTo(cx - curva, cy + curva, cx - raio, cy)
            quadTo(cx - curva, cy - curva, cx, cy - raio)
            close()
        }
        val halo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            isDither = true
            shader = RadialGradient(cx, cy, raio * 2.2f, intArrayOf(0x55E6BE5A, 0x00E6BE5A), null, Shader.TileMode.CLAMP)
        }
        tela.drawCircle(cx, cy, raio * 2.2f, halo)
        tela.drawPath(caminho, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cor })
    }

    private fun desenharOrnamento(tela: Canvas, cx: Float, y: Float) {
        val linha = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = OURO; alpha = 150; strokeWidth = 2.5f }
        tela.drawLine(cx - 260f, y, cx - 36f, y, linha)
        tela.drawLine(cx + 36f, y, cx + 260f, y, linha)
        desenharEstrela(tela, cx, y, 18f, OURO)
    }
}
