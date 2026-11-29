package com.mobile.rabbit.export

import com.mobile.rabbit.data.model.AcertosDaRodada

/** Tipo de uma carta do tabuleiro. */
enum class TipoCarta { LARANJA, VERDE, NEUTRA, ASSASSINA }

/**
 * O que o PDF deve conter.
 * - [TABULEIRO]: só as palavras, sem cores (pode ser compartilhado com todos);
 * - [GABARITO]: tabuleiro pintado com a cor de cada carta (só para os mestres);
 * - [RESUMO_E_GABARITO]: resumo da partida seguido do gabarito.
 */
enum class ConteudoPdf { TABULEIRO, GABARITO, RESUMO_E_GABARITO }

/**
 * Uma carta do tabuleiro.
 *
 * @property palavra palavra escrita na carta.
 * @property tipo papel da carta no jogo.
 */
data class CartaPdf(val palavra: String, val tipo: TipoCarta)

/**
 * Uma jogada (dica e palpites) de uma equipe em uma rodada.
 *
 * @property rodada número da rodada, a partir de 1.
 * @property equipe equipe que jogou ([TipoCarta.LARANJA] ou [TipoCarta.VERDE]).
 * @property dica palavra-dica dada pelo mestre.
 * @property quantidade número de palavras anunciado com a dica.
 */
data class JogadaPdf(
    val rodada: Int,
    val equipe: TipoCarta,
    val dica: String,
    val quantidade: Int
)

/**
 * Tudo o que o [PdfExporter] precisa saber de uma partida.
 *
 * É um modelo simples e independente do banco: o estado real do jogo deve ser convertido
 * para ele antes de exportar. Placar e gráfico saem todos de [acertosPorRodada], a mesma
 * fonte da tela de resultado.
 *
 * @property [nomeLaranja] nome da equipe laranja.
 * @property [nomeVerde] nome da equipe verde.
 * @property [cartas] as 25 cartas do tabuleiro, em ordem de leitura (linha por linha).
 * @property [vencedora] equipe vencedora ([TipoCarta.LARANJA] ou [TipoCarta.VERDE]).
 * @property [encerradaPelaAssassina] `true` se a partida acabou porque a carta assassina foi revelada.
 * @property [jogadas] histórico de jogadas da partida.
 * @property [acertosPorRodada] cartas encontradas por cada equipe em cada rodada.
 */
data class PartidaPdf(
    val nomeLaranja: String,
    val nomeVerde: String,
    val cartas: List<CartaPdf>,
    val vencedora: TipoCarta,
    val encerradaPelaAssassina: Boolean,
    val jogadas: List<JogadaPdf>,
    val acertosPorRodada: List<AcertosDaRodada>
) {
    /** Cartas da equipe laranja reveladas na partida. */
    val pontosLaranja: Int = acertosPorRodada.sumOf { it.laranja }

    /** Cartas da equipe verde reveladas na partida. */
    val pontosVerde: Int = acertosPorRodada.sumOf { it.verde }

    /** Quantidade de rodadas jogadas. */
    val totalRodadas: Int = acertosPorRodada.maxOfOrNull { it.numero } ?: 0
}