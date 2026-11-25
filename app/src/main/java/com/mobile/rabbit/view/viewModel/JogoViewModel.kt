package com.mobile.rabbit.view.viewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.mobile.rabbit.data.model.CartaModel
import com.mobile.rabbit.data.model.CorCarta
import com.mobile.rabbit.data.model.EquipeModel
import com.mobile.rabbit.data.model.PartidaModel
import com.mobile.rabbit.data.model.RodadaModel
import com.mobile.rabbit.utils.Senha
import kotlin.random.Random

/**
 * Guarda o estado e as regras de uma partida de RABBIT.
 *
 * Compartilhado pelas telas de Dica, Jogo e Gabarito, para que todas vejam o mesmo tabuleiro
 *
 * @property cartas as 25 cartas do tabuleiro, ordenadas pela posição (0 a 24).
 * @property equipeDaVez número da equipe (1 ou 2) que joga no momento.
 * @property rodada dados da rodada atual.
 */
class JogoViewModel : ViewModel() {

    private val _cartas = MutableLiveData<List<CartaModel>>()
    val cartas: LiveData<List<CartaModel>> = _cartas

    private val _equipeDaVez = MutableLiveData<Int>()
    val equipeDaVez: LiveData<Int> = _equipeDaVez

    private val _rodada = MutableLiveData<RodadaModel>()
    val rodada: LiveData<RodadaModel> = _rodada

    private var partida: PartidaModel? = null
    private var equipes: List<EquipeModel> = emptyList()
    private var iniciada = false

    var numeroDaRodada = 1
        private set

    var palpitesEscolhidos = 3

    /**
     * Inicia a partida: guarda equipes e senha, decide quem começa e sorteia o tabuleiro.
     *
     * O sorteio acontece uma única vez; chamadas seguintes são ignoradas.
     *
     * @param palavras palavras disponíveis para o sorteio (pelo menos 25 diferentes).
     * @param idioma código do idioma da partida, como "pt" ou "en".
     * @param equipe1 dados da equipe 1.
     * @param equipe2 dados da equipe 2.
     * @param senha senha dos espiões mestres, guardada apenas em hash.
     */
    fun iniciarPartida(
        palavras: List<String>,
        idioma: String,
        equipe1: EquipeModel,
        equipe2: EquipeModel,
        senha: String
    ) {
        if (iniciada) return
        iniciada = true

        partida = PartidaModel(
            dataInicio = System.currentTimeMillis(),
            idioma = idioma,
            senhaHash = Senha.hash(senha)
        )
        equipes = listOf(equipe1, equipe2)

        val equipeInicial = sortearEquipeInicial()
        _equipeDaVez.value = equipeInicial
        _cartas.value = gerarTabuleiro(palavras, equipeInicial)
    }

    /**
     * Busca o nome de uma equipe
     */
    fun nomeDaEquipe(numero: Int): String? =
        equipes.firstOrNull { it.numero == numero }?.nome

    /**
     * Busca o nome do espião mestre de uma equipe
     */
    fun mestreDaEquipe(numero: Int): String? =
        equipes.firstOrNull { it.numero == numero }?.mestre

    /**
     * Confere a senha digitada para abrir o gabarito
     */
    fun senhaConfere(tentativa: String): Boolean {
        val hash = partida?.senhaHash
        return !hash.isNullOrEmpty() && Senha.hash(tentativa) == hash
    }

    /**
     * Sorteia qual equipe começa a partida
     */
    private fun sortearEquipeInicial(): Int =
        if (Random.nextBoolean()) 1 else 2

    /**
     * Converte o número de uma equipe na cor da carta correspondente
     */
    private fun corDaEquipe(numero: Int): CorCarta =
        if (numero == 1) CorCarta.EQUIPE_1 else CorCarta.EQUIPE_2

    /**
     * Sorteia 25 palavras e distribui os papéis das cartas: 9 para a equipe que começa,
     * 8 para a outra, 7 neutras e 1 assassino.
     *
     * @param palavras palavras disponíveis
     * @param equipeInicial número da equipe que começa e que fica com 9 cartas
     * @return as 25 cartas
     */
    private fun gerarTabuleiro(palavras: List<String>, equipeInicial: Int): List<CartaModel> {
        val unicas = palavras.distinct()

        val outraEquipe = if (equipeInicial == 1) 2 else 1
        val cores = buildList {
            repeat(9) { add(corDaEquipe(equipeInicial)) }
            repeat(8) { add(corDaEquipe(outraEquipe)) }
            repeat(7) { add(CorCarta.NEUTRA) }
            add(CorCarta.ASSASSINO)
        }.shuffled()

        return unicas.shuffled().take(25).mapIndexed { i, palavra ->
            CartaModel(partidaId = 0L, posicao = i, palavra = palavra, cor = cores[i])
        }
    }

    /**
     * Registra a dica do mestre para a equipe da vez, usando [palpitesEscolhidos].
     *
     * A dica é guardada em maiúsculas e sem espaços nas pontas. Depois do registro, a
     * escolha de palpites volta a 3 para a próxima dica.
     *
     * @param dica palavra dada pelo mestre à equipe.
     */
    fun registrarDica(dica: String) {
        val equipe = _equipeDaVez.value ?: return
        _rodada.value = RodadaModel(
            partidaId = 0L,
            equipe = equipe,
            numero = numeroDaRodada,
            dica = dica.trim().uppercase(),
            palpitesPermitidos = palpitesEscolhidos
        )
        palpitesEscolhidos = 3
    }
}