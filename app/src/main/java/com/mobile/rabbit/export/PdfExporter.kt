package com.mobile.rabbit.export

import android.content.Context
import android.content.res.Configuration
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.ContextCompat
import com.mobile.rabbit.R
import java.io.OutputStream
import java.text.DateFormat
import java.util.Date

/**
 * Gera o PDF do RABBIT (tabuleiro, gabarito e resumo da partida) com a API nativa [PdfDocument].
 * O PDF sempre usa as cores do tema claro e os textos no idioma do app, qualquer que seja
 * o tema do aparelho.
 */
object PdfExporter {
    private const val LARGURA = 595
    private const val ALTURA = 842
    private const val MARGEM = 40f
    private const val COLUNAS = 5
    private const val ESPACO = 8f
    private const val ALTURA_CARTA = 96f
    private const val ALTURA_GRAFICO = 110f

    /**
     * Escreve o PDF no fluxo de saída informado.
     * @param [contexto] contexto usado para ler textos e cores.
     * @param [partida] dados da partida a exportar.
     * @param [conteudo] o que o PDF deve conter.
     * @param [destino] fluxo onde o PDF é gravado; quem chama é responsável por fechá-lo.
     */
    fun gerar(contexto: Context, partida: PartidaPdf, conteudo: ConteudoPdf, destino: OutputStream) {
        val ctx = contextoClaro(contexto)
        val documento = PdfDocument()
        var numeroPagina = 1

        /**
         * Função anonima apenas para cria uma nova página no PDF.
         * @param [desenho] desenho a ser feito na página.
         */
        fun novaPagina(desenho: (Canvas) -> Unit) {
            val info = PdfDocument.PageInfo.Builder(LARGURA, ALTURA, numeroPagina++).create()
            val pagina = documento.startPage(info)
            desenho(pagina.canvas)
            documento.finishPage(pagina)
        }

        try {
            when (conteudo) {
                ConteudoPdf.TABULEIRO -> novaPagina { desenharMapa(it, ctx, partida, false) }
                ConteudoPdf.GABARITO -> novaPagina { desenharMapa(it, ctx, partida, true) }
                ConteudoPdf.RESUMO_E_GABARITO -> {
                    novaPagina { desenharResumo(it, ctx, partida) }
                    novaPagina { desenharMapa(it, ctx, partida, true) }
                }
            }
            documento.writeTo(destino)
        } finally {
            documento.close()
        }
    }

    /**
     * Cria um contexto igual ao original, mas com o tema claro, para o PDF não mudar com o tema.
     * @param contexto contexto original.
     * @return contexto com o modo noturno desligado.
     */
    private fun contextoClaro(contexto: Context): Context {
        val configuracao = Configuration(contexto.resources.configuration)
        configuracao.uiMode = (configuracao.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
                Configuration.UI_MODE_NIGHT_NO
        return contexto.createConfigurationContext(configuracao)
    }

    /**
     * Lê uma cor do tema.
     * @param [ctx] contexto do app.
     * @param [recurso] identificador da cor.
     * @return cor em formato ARGB.
     */
    private fun cor(ctx: Context, recurso: Int): Int = ContextCompat.getColor(ctx, recurso)

    /**
     * Cria um pincel de texto.
     * @param [cor] cor do texto.
     * @param [tamanho] tamanho da fonte.
     * @param [negrito] `true` se a fonte deve estar em negrito.
     * @param [alinhamento] alinhamento do texto.
     * @return pincel configurado.
     */
    private fun texto(cor: Int, tamanho: Float, negrito: Boolean = false, alinhamento: Paint.Align = Paint.Align.LEFT
    ): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = cor
        textSize = tamanho
        typeface = if (negrito) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        textAlign = alinhamento
    }

    /**
     * Cria um pincel de preenchimento.
     * @param [cor] cor do preenchimento.
     * @return pincel configurado.
     */
    private fun preenchimento(cor: Int): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = cor
        style = Paint.Style.FILL
    }

    /**
     * Cria um pincel de contorno.
     * @param [cor] cor do contorno.
     * @return pincel configurado.
     */
    private fun contorno(cor: Int): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = cor
        style = Paint.Style.STROKE
        strokeWidth = 1f
    }

    /**
     * Obtem o nome da equipe do tipo da carta.
     * @param [partida] dados da partida.
     * @param [tipo] papel da equipe.
     * @return nome da equipe.
     */
    private fun nomeEquipe(partida: PartidaPdf, tipo: TipoCarta): String =
        if (tipo == TipoCarta.LARANJA) partida.nomeLaranja else partida.nomeVerde

    /**
     * Obtem cor da equipe.
     * @param [ctx] contexto do app.
     * @param [tipo] papel da equipe.
     * @return cor da equipe.
     */
    private fun corEquipe(ctx: Context, tipo: TipoCarta): Int =
        cor(ctx, if (tipo == TipoCarta.LARANJA) R.color.rabbit_orange else R.color.rabbit_green)

    /**
     * Obtem Cor do texto que tem bom contraste sobre a cor da equipe.
     * @param [ctx] contexto do app.
     * @param [tipo] papel da equipe.
     * @return cor do texto.
     */
    private fun corSobreEquipe(ctx: Context, tipo: TipoCarta): Int =
        cor(ctx, if (tipo == TipoCarta.LARANJA) R.color.on_background else R.color.on_primary)

    /**
     * Define as cores de uma carta no gabarito.
     * @param [ctx] contexto do app.
     * @param [tipo] papel da carta.
     * @return par (cor de fundo, cor do texto) com bom contraste.
     */
    private fun estiloDaCarta(ctx: Context, tipo: TipoCarta): Pair<Int, Int> = when (tipo) {
        TipoCarta.LARANJA, TipoCarta.VERDE -> Pair(corEquipe(ctx, tipo), corSobreEquipe(ctx, tipo))
        TipoCarta.NEUTRA -> Pair(cor(ctx, R.color.surface_variant), cor(ctx, R.color.on_background))
        TipoCarta.ASSASSINA -> Pair(cor(ctx, R.color.on_background), cor(ctx, R.color.on_primary))
    }

    /**
     * Nome do papel da carta, no idioma do app.
     * @param [ctx] contexto do app.
     * @param [tipo] papel da carta.
     * @return nome do papel.
     */
    private fun nomePapel(ctx: Context, tipo: TipoCarta): String = when (tipo) {
        TipoCarta.LARANJA -> ctx.getString(R.string.team_orange)
        TipoCarta.VERDE -> ctx.getString(R.string.team_green)
        TipoCarta.NEUTRA -> ctx.getString(R.string.card_role_neutral)
        TipoCarta.ASSASSINA -> ctx.getString(R.string.card_role_assassin)
    }

    /**
     * Letra que identifica o papel da carta.
     * @param [ctx] contexto do app.
     * @param [tipo] papel da carta.
     * @return letra do papel.
     */
    private fun marcador(ctx: Context, tipo: TipoCarta): String =
        nomePapel(ctx, tipo).first().uppercaseChar().toString()

    /**
     * Reduz o tamanho do texto até ele caber na largura máxima.
     * @param [pintura] pintura a ajustar.
     * @param [conteudo] texto que será medido.
     * @param [larguraMaxima] largura disponível.
     * @param [tamanhoMaximo] tamanho inicial.
     */
    private fun ajustarTexto(pintura: Paint, conteudo: String, larguraMaxima: Float, tamanhoMaximo: Float) {
        var tamanho = tamanhoMaximo
        pintura.textSize = tamanho
        while (pintura.measureText(conteudo) > larguraMaxima && tamanho > 7f) {
            tamanho -= 0.5f
            pintura.textSize = tamanho
        }
    }

    /**
     * Desenha a marca, o título da página e o rodapé.
     * @param [canvas] onde desenhar.
     * @param [ctx] contexto do app.
     * @param [titulo] texto do título.
     * @param [subtitulo] texto do rodapé.
     * @return posição vertical onde o conteúdo da página pode começar.
     */
    private fun desenharCabecalho(canvas: Canvas, ctx: Context, titulo: String, subtitulo: String): Float {
        val verde = cor(ctx, R.color.rabbit_green)
        val laranja = cor(ctx, R.color.rabbit_orange)
        val tinta = cor(ctx, R.color.on_background)
        val suave = cor(ctx, R.color.on_surface_muted)

        canvas.drawText(ctx.getString(R.string.app_name), MARGEM, 56f, texto(verde, 26f, true))
        canvas.drawText(ctx.getString(R.string.app_tagline), MARGEM, 74f, texto(suave, 11f))
        canvas.drawRect(MARGEM, 86f, MARGEM + 60f, 91f, preenchimento(laranja))
        canvas.drawRect(MARGEM + 64f, 86f, MARGEM + 124f, 91f, preenchimento(verde))
        canvas.drawText(titulo, MARGEM, 128f, texto(tinta, 20f, true))
        canvas.drawText(subtitulo, MARGEM, 148f, texto(suave, 12f))

        val data = DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date())
        canvas.drawText(data, MARGEM, ALTURA - 30f, texto(suave, 9f))
        canvas.drawText(
            ctx.getString(R.string.app_name), LARGURA - MARGEM, ALTURA - 30f,
            texto(suave, 9f, alinhamento = Paint.Align.RIGHT)
        )
        return 176f
    }

    /**
     * Desenha o tabuleiro 5x5. Com [mostrarCores], pinta cada carta com a cor do seu papel
     * e escreve a letra do papel; sem ele, as cartas ficam neutras (palavras apenas).
     * @param [canvas] onde desenhar.
     * @param [ctx] contexto do app.
     * @param [partida] dados da partida.
     * @param [mostrarCores] `true` para mostrar a cor de cada carta.
     * @return posição vertical onde o conteúdo da página pode começar.
     */
    private fun desenharMapa(canvas: Canvas, ctx: Context, partida: PartidaPdf, mostrarCores: Boolean) {
        val titulo = ctx.getString(if (mostrarCores) R.string.key_title else R.string.nav_label_jogo)
        val subtitulo = "${partida.nomeLaranja} \u00b7 ${partida.nomeVerde}"
        val topo = desenharCabecalho(canvas, ctx, titulo, subtitulo)

        val larguraCarta = (LARGURA - 2 * MARGEM - (COLUNAS - 1) * ESPACO) / COLUNAS
        val tinta = cor(ctx, R.color.on_background)
        val borda = cor(ctx, R.color.outline)

        partida.cartas.take(COLUNAS * COLUNAS).forEachIndexed { i, carta ->
            val esquerda = MARGEM + (i % COLUNAS) * (larguraCarta + ESPACO)
            val cima = topo + (i / COLUNAS) * (ALTURA_CARTA + ESPACO)
            val retangulo = RectF(esquerda, cima, esquerda + larguraCarta, cima + ALTURA_CARTA)

            val (fundo, corTexto) = if (mostrarCores) { estiloDaCarta(ctx, carta.tipo) }
            else { Pair(cor(ctx, R.color.surface), tinta) }

            canvas.drawRoundRect(retangulo, 8f, 8f, preenchimento(fundo))
            canvas.drawRoundRect(retangulo, 8f, 8f, contorno(borda))

            val pincelPalavra = texto(corTexto, 14f, true, Paint.Align.CENTER)
            ajustarTexto(pincelPalavra, carta.palavra, larguraCarta - 12f, 14f)
            val centroY = retangulo.centerY() - (pincelPalavra.descent() + pincelPalavra.ascent()) / 2
            canvas.drawText(carta.palavra, retangulo.centerX(), centroY, pincelPalavra)

            if (mostrarCores) {
                canvas.drawText(marcador(ctx, carta.tipo), esquerda + 7f, cima + 15f, texto(corTexto, 10f, true))
            }
        }

        if (mostrarCores) {
            val fimGrade = topo + COLUNAS * ALTURA_CARTA + (COLUNAS - 1) * ESPACO
            val contagem = ctx.getString(
                R.string.key_summary,
                partida.cartas.count { it.tipo == TipoCarta.LARANJA },
                partida.cartas.count { it.tipo == TipoCarta.VERDE },
                partida.cartas.count { it.tipo == TipoCarta.NEUTRA },
                partida.cartas.count { it.tipo == TipoCarta.ASSASSINA }
            )
            val legenda = TipoCarta.values().joinToString(" \u00b7 ") {
                "${marcador(ctx, it)} = ${nomePapel(ctx, it)}"
            }
            canvas.drawText(contagem, MARGEM, fimGrade + 28f, texto(tinta, 11f, true))
            canvas.drawText(legenda, MARGEM, fimGrade + 46f, texto(cor(ctx, R.color.on_surface_muted), 10f))
        }
    }

    /**
     * Desenha o resumo: equipe vencedora, placar, gráfico de acertos por rodada e a lista de dicas
     * de cada equipe.
     * @param [canvas] onde desenhar.
     * @param [ctx] contexto do app.
     * @param [partida] dados da partida.
     * @return posição vertical onde o conteúdo da página pode começar.
     */
    private fun desenharResumo(canvas: Canvas, ctx: Context, partida: PartidaPdf) {
        val tinta = cor(ctx, R.color.on_background)
        val suave = cor(ctx, R.color.on_surface_muted)
        val titulo = ctx.getString(R.string.summary_title)
        val subtitulo = "${partida.nomeLaranja} \u00b7 ${partida.nomeVerde}"
        var y = desenharCabecalho(canvas, ctx, titulo, subtitulo)

        val perdedora = if (partida.vencedora == TipoCarta.LARANJA) TipoCarta.VERDE else TipoCarta.LARANJA
        val pontosVencedora = if (partida.vencedora == TipoCarta.LARANJA) partida.pontosLaranja else partida.pontosVerde
        val pontosPerdedora = if (perdedora == TipoCarta.LARANJA) partida.pontosLaranja else partida.pontosVerde

        val faixa = RectF(MARGEM, y, LARGURA - MARGEM, y + 56f)
        canvas.drawRoundRect(faixa, 10f, 10f, preenchimento(corEquipe(ctx, partida.vencedora)))
        val textoFaixa = ctx.getString(
            R.string.summary_winner_score, nomeEquipe(partida, partida.vencedora), pontosVencedora, pontosPerdedora
        )
        val pincelFaixa = texto(corSobreEquipe(ctx, partida.vencedora), 18f, true, Paint.Align.CENTER)
        ajustarTexto(pincelFaixa, textoFaixa, faixa.width() - 24f, 18f)
        canvas.drawText(textoFaixa, faixa.centerX(), faixa.centerY() - (pincelFaixa.descent() + pincelFaixa.ascent()) / 2, pincelFaixa)
        y += 78f

        val resumoRodadas = ctx.getString(
            if (partida.encerradaPelaAssassina) R.string.summary_rounds_assassin else R.string.summary_rounds_normal,
            partida.totalRodadas
        )
        canvas.drawText(resumoRodadas, MARGEM, y, texto(suave, 12f))
        y += 30f

        canvas.drawText(ctx.getString(R.string.result_chart_title), MARGEM, y, texto(tinta, 13f, true))
        y += 18f
        y = desenharGrafico(canvas, ctx, partida, y) + 30f

        desenharListaDeDicas(canvas, ctx, partida, y)
    }

    /**
     * Desenha as barras de acertos por rodada (uma por equipe) e a legenda.
     * @param [canvas] onde desenhar.
     * @param [ctx] contexto do app.
     * @param [partida] dados da partida.
     * @param [topo] posição vertical onde desenhar.
     * @return posição vertical onde desenhar.
     */
    private fun desenharGrafico(canvas: Canvas, ctx: Context, partida: PartidaPdf, topo: Float): Float {
        val suave = cor(ctx, R.color.on_surface_muted)
        val rodadas = partida.totalRodadas.coerceAtLeast(1)
        val maximo = partida.jogadas.maxOfOrNull { it.acertos }?.coerceAtLeast(1) ?: 1
        val base = topo + ALTURA_GRAFICO
        val larguraGrupo = (LARGURA - 2 * MARGEM) / rodadas
        val larguraBarra = minOf(18f, larguraGrupo / 3f)

        canvas.drawLine(MARGEM, base, LARGURA - MARGEM, base, contorno(cor(ctx, R.color.outline)))
        for (rodada in 1..rodadas) {
            val centro = MARGEM + (rodada - 0.5f) * larguraGrupo
            val equipes = listOf(TipoCarta.LARANJA, TipoCarta.VERDE)
            equipes.forEachIndexed { indice, equipe ->
                val acertos = partida.jogadas.filter { it.rodada == rodada && it.equipe == equipe }.sumOf { it.acertos }
                val altura = ALTURA_GRAFICO * acertos / maximo
                val esquerda = centro + (indice - 1) * (larguraBarra + 2f) + 1f
                canvas.drawRect(esquerda, base - altura, esquerda + larguraBarra, base, preenchimento(corEquipe(ctx, equipe)))
            }
            canvas.drawText(
                ctx.getString(R.string.result_round_short, rodada), centro, base + 14f,
                texto(suave, 9f, alinhamento = Paint.Align.CENTER)
            )
        }

        var x = MARGEM
        val yLegenda = base + 34f
        listOf(TipoCarta.LARANJA, TipoCarta.VERDE).forEach { equipe ->
            canvas.drawRect(x, yLegenda - 8f, x + 8f, yLegenda, preenchimento(corEquipe(ctx, equipe)))
            val nome = nomeEquipe(partida, equipe)
            canvas.drawText(nome, x + 13f, yLegenda, texto(suave, 10f))
            x += 13f + texto(suave, 10f).measureText(nome) + 18f
        }
        return yLegenda
    }

    /**
     * Lista as dicas de cada equipe em duas colunas; para de desenhar ao chegar ao fim da página.
     * @param [canvas] onde desenhar.
     * @param [ctx] contexto do app.
     * @param [partida] dados da partida.
     * @param [topo] posição vertical onde desenhar.
     * @return posição vertical onde desenhar.
     */
    private fun desenharListaDeDicas(canvas: Canvas, ctx: Context, partida: PartidaPdf, topo: Float) {
        val tinta = cor(ctx, R.color.on_background)
        val colunaLarga = (LARGURA - 2 * MARGEM) / 2
        val limite = ALTURA - 60f

        listOf(TipoCarta.LARANJA, TipoCarta.VERDE).forEachIndexed { indice, equipe ->
            val x = MARGEM + indice * colunaLarga
            var y = topo
            canvas.drawRect(x, y - 9f, x + 8f, y - 1f, preenchimento(corEquipe(ctx, equipe)))
            canvas.drawText(nomeEquipe(partida, equipe), x + 13f, y, texto(tinta, 12f, true))
            y += 20f
            partida.jogadas.filter { it.equipe == equipe }.sortedBy { it.rodada }.forEach { jogada ->
                if (y <= limite) {
                    val linha = ctx.getString(R.string.summary_round_entry, jogada.rodada, jogada.dica, jogada.quantidade)
                    canvas.drawText(linha, x, y, texto(tinta, 11f))
                    y += 16f
                }
            }
        }
    }
}
