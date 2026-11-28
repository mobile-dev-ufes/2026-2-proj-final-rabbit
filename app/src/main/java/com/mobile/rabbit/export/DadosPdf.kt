package com.mobile.rabbit.export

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
 * @property acertos cartas da própria equipe reveladas na jogada.
 */
data class JogadaPdf(
    val rodada: Int,
    val equipe: TipoCarta,
    val dica: String,
    val quantidade: Int,
    val acertos: Int
)

/**
 * Tudo o que o [PdfExporter] precisa saber de uma partida.
 *
 * É um modelo simples e independente do banco: o estado real do jogo deve ser convertido
 * para ele antes de exportar.
 *
 * @property [nomeLaranja] nome da equipe laranja.
 * @property [nomeVerde] nome da equipe verde.
 * @property [cartas] as 25 cartas do tabuleiro, em ordem de leitura (linha por linha).
 * @property [vencedora] equipe vencedora ([TipoCarta.LARANJA] ou [TipoCarta.VERDE]).
 * @property [encerradaPelaAssassina] `true` se a partida acabou porque a carta assassina foi revelada.
 * @property [jogadas] histórico de jogadas da partida.
 */
data class PartidaPdf(
    val nomeLaranja: String,
    val nomeVerde: String,
    val cartas: List<CartaPdf>,
    val vencedora: TipoCarta,
    val encerradaPelaAssassina: Boolean,
    val jogadas: List<JogadaPdf>
) {
    /** Total de acertos da equipe laranja. */
    val pontosLaranja: Int
        get() = jogadas.filter { it.equipe == TipoCarta.LARANJA }.sumOf { it.acertos }

    /** Total de acertos da equipe verde. */
    val pontosVerde: Int
        get() = jogadas.filter { it.equipe == TipoCarta.VERDE }.sumOf { it.acertos }

    /** Quantidade de rodadas jogadas. */
    val totalRodadas: Int
        get() = jogadas.maxOfOrNull { it.rodada } ?: 0

    companion object {
        /**
         * Partida de exemplo, usada enquanto o estado real do jogo não está ligado ao PDF.
         *
         * @return uma partida completa com tabuleiro, jogadas e vencedora.
         */
        fun exemplo(): PartidaPdf {
            val palavras = listOf(
                "Cavalo", "Banco", "Lua", "Ponte", "Rei", "Chave", "Mar", "Gato", "Folha", "Ouro",
                "Vidro", "Carta", "Sol", "Rede", "Dente", "Pena", "Navio", "Coroa", "Pedra", "Fogo",
                "Mesa", "Lobo", "Hotel", "Anel", "Tigre"
            )
            val papeis = "LVNNLVLXVLNVLNLVVNLNLVLVN"
            val cartas = palavras.mapIndexed { i, palavra ->
                val tipo = when (papeis[i]) {
                    'L' -> TipoCarta.LARANJA
                    'V' -> TipoCarta.VERDE
                    'X' -> TipoCarta.ASSASSINA
                    else -> TipoCarta.NEUTRA
                }
                CartaPdf(palavra, tipo)
            }
            val dicasLaranja = listOf("Onda", "Tempo", "Realeza", "Metal", "Calor")
            val dicasVerde = listOf("Frio", "Campo", "Gelo", "Oficina", "Porta")
            val quantLaranja = listOf(2, 2, 3, 3, 2)
            val quantVerde = listOf(3, 2, 2, 2, 3)
            val acertosLaranja = listOf(1, 2, 2, 3, 1)
            val acertosVerde = listOf(2, 1, 2, 1, 2)
            val jogadas = (0 until 5).flatMap { i ->
                listOf(
                    JogadaPdf(i + 1, TipoCarta.LARANJA, dicasLaranja[i], quantLaranja[i], acertosLaranja[i]),
                    JogadaPdf(i + 1, TipoCarta.VERDE, dicasVerde[i], quantVerde[i], acertosVerde[i])
                )
            }
            return PartidaPdf(
                nomeLaranja = "Orelhas de fogo",
                nomeVerde = "Trevos da sorte",
                cartas = cartas,
                vencedora = TipoCarta.LARANJA,
                encerradaPelaAssassina = false,
                jogadas = jogadas
            )
        }
    }
}
