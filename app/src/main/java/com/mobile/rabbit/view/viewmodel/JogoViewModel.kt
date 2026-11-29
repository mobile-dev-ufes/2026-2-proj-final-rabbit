package com.mobile.rabbit.view.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.mobile.rabbit.data.model.CartaModel
import com.mobile.rabbit.data.model.CorCarta
import com.mobile.rabbit.data.model.EquipeModel
import com.mobile.rabbit.data.model.PartidaModel
import com.mobile.rabbit.data.model.RodadaModel
import com.mobile.rabbit.data.model.paraAcertosDaRodada
import com.mobile.rabbit.export.CartaPdf
import com.mobile.rabbit.export.JogadaPdf
import com.mobile.rabbit.export.PartidaPdf
import com.mobile.rabbit.export.TipoCarta
import com.mobile.rabbit.utils.Senha
import kotlin.random.Random
import android.util.Log
import com.mobile.rabbit.data.repository.PartidaRepository
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * Guarda o estado e as regras de uma partida de RABBIT.
 *
 * Compartilhado pelas telas de Dica, Jogo e Gabarito, para que todas vejam o mesmo tabuleiro.
 *
 * @param application aplicação, usada para acessar o banco e outros recursos sem guardar uma Activity.
 * @property cartas as 25 cartas do tabuleiro, ordenadas pela posição (0 a 24).
 * @property equipeDaVez número da equipe (1 ou 2) que joga no momento.
 * @property rodada dados da rodada atual.
 * @property rodadas todas as rodadas da partida, na ordem em que aconteceram; a última é a atual.
 * @property estado fase em que a partida se encontra.
 * @property vencedor número da equipe vencedora, ou `null` se a partida não terminou.
 * @property motivoFim motivo do fim da partida, ou `null` se ela não terminou.
 */
class JogoViewModel(application: Application) : AndroidViewModel(application) {

    private val _cartas = MutableLiveData<List<CartaModel>>()
    val cartas: LiveData<List<CartaModel>> = _cartas

    private val _equipeDaVez = MutableLiveData<Int>()
    val equipeDaVez: LiveData<Int> = _equipeDaVez

    private val _rodada = MutableLiveData<RodadaModel>()
    val rodada: LiveData<RodadaModel> = _rodada

    private val _rodadas = MutableLiveData<List<RodadaModel>>(emptyList())
    val rodadas: LiveData<List<RodadaModel>> = _rodadas

    private val _estado = MutableLiveData(EstadoPartida.AGUARDANDO_DICA)
    val estado: LiveData<EstadoPartida> = _estado

    private val _vencedor = MutableLiveData<Int?>()
    val vencedor: LiveData<Int?> = _vencedor

    private val _motivoFim = MutableLiveData<MotivoFim?>()
    val motivoFim: LiveData<MotivoFim?> = _motivoFim

    private var partida: PartidaModel? = null
    private var equipes: List<EquipeModel> = emptyList()
    private var iniciada = false

    /** Acesso ao banco local (Room), onde a partida é guardada. */
    private val repositorio = PartidaRepository(application)

    /** Fila de gravação: executa uma tarefa por vez, em segundo plano, na ordem em que chegam. */
    private val escritor: ExecutorService = Executors.newSingleThreadExecutor()

    /** Id da partida no banco; é 0 até a gravação inicial terminar. */
    @Volatile
    private var partidaId = 0L

    /** Id da rodada atual no banco; é 0 até ela ser gravada. */
    @Volatile
    private var rodadaId = 0L

    /** Número da rodada em andamento, começando em 1. */
    var numeroDaRodada = 1
        private set

    /**
     * Quantidade de palpites escolhida na tela de Dica.
     *
     * Nunca passa de [maximoDePalpites], mesmo que o valor guardado seja maior.
     */
    var palpitesEscolhidos = 3
        get() = field.coerceAtMost(maximoDePalpites)

    /**
     * Máximo de palpites que a equipe da vez pode pedir: o menor entre 9 e o número de cartas
     * dela que ainda não foram reveladas. Nunca é menor que 1.
     */
    val maximoDePalpites: Int
        get() {
            val equipe = _equipeDaVez.value ?: return 9
            val cartas = _cartas.value ?: return 9
            return restantes(cartas, equipe).coerceIn(1, 9)
        }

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
        idioma: String = "pt",
        equipe1: EquipeModel,
        equipe2: EquipeModel,
        senha: String
    ) {
        if (iniciada) return
        iniciada = true

        val novaPartida = PartidaModel(
            dataInicio = System.currentTimeMillis(),
            idioma = idioma,
            senhaHash = Senha.hash(senha)
        )
        val listaDeEquipes = listOf(equipe1, equipe2)
        partida = novaPartida
        equipes = listaDeEquipes

        val equipeInicial = sortearEquipeInicial()
        val cartasSorteadas = gerarTabuleiro(palavras, equipeInicial)
        _equipeDaVez.value = equipeInicial

        escritor.execute {
            try {
                partidaId = repositorio.iniciarPartida(novaPartida, listaDeEquipes, cartasSorteadas)
                _cartas.postValue(repositorio.getTabuleiro(partidaId))
            } catch (e: Exception) {
                Log.e("RABBIT", "Falha ao gravar a partida; o jogo segue sem salvar", e)
                _cartas.postValue(cartasSorteadas)
            }
        }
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
        require(unicas.size >= 25) { "São necessárias pelo menos 25 palavras diferentes" }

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
        val nova = RodadaModel(
            partidaId = 0L,
            equipe = equipe,
            numero = numeroDaRodada,
            dica = dica.trim().uppercase(),
            palpitesPermitidos = palpitesEscolhidos
        )
        _rodada.value = nova
        _rodadas.value = _rodadas.value.orEmpty() + nova
        gravar { rodadaId = repositorio.registrarRodada(nova.copy(partidaId = partidaId)) }
        palpitesEscolhidos = 3
        _estado.value = EstadoPartida.JOGANDO
    }

    /**
     * Revela uma carta e aplica as regras do jogo.
     *
     * Acerto na própria equipe soma um acerto na rodada; neutra, carta do adversário ou
     * excesso de palpites passam a vez; o assassino faz o adversário vencer. A equipe também
     * vence ao revelar a sua última carta. Ignora a jogada se a partida não está em [EstadoPartida.JOGANDO]
     * ou se a carta já foi revelada.
     *
     * @param posicao posição da carta no tabuleiro (0 a 24).
     */
    fun revelarCarta(posicao: Int) {
        val lista = _cartas.value ?: return
        val rodada = _rodada.value ?: return
        val equipe = _equipeDaVez.value ?: return
        if (_estado.value != EstadoPartida.JOGANDO) return
        val carta = lista[posicao]
        if (carta.revelada) return

        val atualizada = lista.toMutableList().also { it[posicao] = carta.copy(revelada = true) }
        _cartas.value = atualizada
        gravar { repositorio.revelarCarta(carta.id) }

        when {
            carta.cor == CorCarta.ASSASSINO -> finalizar(outraEquipe(equipe), MotivoFim.ASSASSINO)

            carta.cor == corDaEquipe(equipe) -> {
                val novaRodada = rodada.copy(acertos = rodada.acertos + 1)
                atualizarRodadaAtual(novaRodada)
                gravar { repositorio.atualizarAcertosRodada(rodadaId, novaRodada.acertos) }
                when {
                    restantes(atualizada, equipe) == 0 -> finalizar(equipe, MotivoFim.TODAS_AS_PALAVRAS)
                    novaRodada.acertos >= rodada.palpitesPermitidos -> passarAVez()
                }
            }

            else -> {
                val adversario = outraEquipe(equipe)
                val ehCartaAdversario = carta.cor == corDaEquipe(adversario)

                if (ehCartaAdversario) {
                    val novaRodada = rodada.copy(acertosAdversario = rodada.acertosAdversario + 1)
                    atualizarRodadaAtual(novaRodada)
                    gravar { repositorio.atualizarAcertosAdversarioRodada(rodadaId, novaRodada.acertosAdversario) }
                }

                val ultimaDoAdversario = ehCartaAdversario && restantes(atualizada, adversario) == 0
                if (ultimaDoAdversario) finalizar(adversario, MotivoFim.TODAS_AS_PALAVRAS) else passarAVez()
            }
        }
    }

    /**
     * Encerra a vez da equipe atual, a pedido dos jogadores, e passa para a equipe adversária.
     *
     * Só vale enquanto a equipe está escolhendo cartas ([EstadoPartida.JOGANDO]). Os acertos já
     * feitos na rodada continuam contando; os palpites que sobraram são perdidos. Em seguida o
     * mestre da outra equipe dá a nova dica.
     */
    fun encerrarVez() {
        if (_estado.value != EstadoPartida.JOGANDO) return
        passarAVez()
    }

    /**
     * Devolve o número da outra equipe
     *
     * @param equipe número da equipe (1 ou 2)
     */
    private fun outraEquipe(equipe: Int): Int = if (equipe == 1) 2 else 1

    /**
     * Conta as cartas de uma equipe que já foram reveladas.
     *
     * @param equipe número da equipe (1 ou 2).
     * @return quantidade de cartas reveladas dessa equipe, de 0 até o total dela.
     */
    fun cartasEncontradas(equipe: Int): Int =
        _cartas.value.orEmpty().count { it.cor == corDaEquipe(equipe) && it.revelada }

    /**
     * Conta as cartas de uma equipe que ainda não foram rereveladas
     *
     * @param cartas cartas do tabuleiro
     * @param equipe número da equipe (1 ou 2)
     */
    private fun restantes(cartas: List<CartaModel>, equipe: Int): Int =
        cartas.count { it.cor == corDaEquipe(equipe) && !it.revelada }

    /** Passa a vez para a outra equipe, abre a próxima rodada e espera a nova dica. */
    private fun passarAVez() {
        val equipe = _equipeDaVez.value ?: return
        numeroDaRodada++
        _equipeDaVez.value = outraEquipe(equipe)
        _estado.value = EstadoPartida.AGUARDANDO_DICA
    }

    /**
     * Atualiza a rodada atual e a sua cópia na lista de rodadas da partida.
     *
     * @param rodada a rodada atual, já com os novos dados
     */
    private fun atualizarRodadaAtual(rodada: RodadaModel) {
        _rodada.value = rodada
        _rodadas.value = _rodadas.value.orEmpty().dropLast(1) + rodada
    }

    /**
     * Encerra a partida.
     *
     * @param vencedor número da equipe vencedora (1 ou 2).
     * @param motivo o que levou ao fim da partida.
     */
    private fun finalizar(vencedor: Int, motivo: MotivoFim) {
        gravar { repositorio.finalizarPartida(partidaId, vencedor) }
        _motivoFim.value = motivo
        _vencedor.value = vencedor
        _estado.value = EstadoPartida.FINALIZADA
    }

    /**
     * Converte o estado atual da partida para o modelo de exportação [PartidaPdf].
     */
    fun obterPartidaPdf(): PartidaPdf {
        val cartasPdf = cartas.value.orEmpty().map { carta ->
            val tipo = when (carta.cor) {
                CorCarta.EQUIPE_1 -> TipoCarta.LARANJA
                CorCarta.EQUIPE_2 -> TipoCarta.VERDE
                CorCarta.NEUTRA -> TipoCarta.NEUTRA
                CorCarta.ASSASSINO -> TipoCarta.ASSASSINA
            }
            CartaPdf(carta.palavra, tipo)
        }

        val vencedoraEquipe = when (vencedor.value) {
            1 -> TipoCarta.LARANJA
            else -> TipoCarta.VERDE
        }

        val assassinoRevelado = cartas.value.orEmpty().any {
            it.cor == CorCarta.ASSASSINO && it.revelada
        }

        val jogadasPdf = _rodadas.value.orEmpty().map { r ->
            JogadaPdf(
                rodada = r.numero,
                equipe = if (r.equipe == 1) TipoCarta.LARANJA else TipoCarta.VERDE,
                dica = r.dica,
                quantidade = r.palpitesPermitidos
            )
        }

        return PartidaPdf(
            nomeLaranja = nomeDaEquipe(1) ?: "Laranja",
            nomeVerde = nomeDaEquipe(2) ?: "Verde",
            cartas = cartasPdf,
            vencedora = vencedoraEquipe,
            encerradaPelaAssassina = assassinoRevelado,
            jogadas = jogadasPdf,
            acertosPorRodada = _rodadas.value.orEmpty().paraAcertosDaRodada()
        )
    }

    /**
     * Coloca uma gravação na fila, para rodar em segundo plano depois das anteriores.
     *
     * Se a gravação falhar, o erro vai para o Logcat e o jogo continua sem ser interrompido.
     *
     * @param acao o que gravar no banco.
     */
    private fun gravar(acao: () -> Unit) {
        escritor.execute {
            try {
                acao()
            } catch (e: Exception) {
                Log.e("RABBIT", "Falha ao gravar no banco", e)
            }
        }
    }

    /** Encerra a fila de gravação, deixando terminar as tarefas que já estavam nela. */
    override fun onCleared() {
        super.onCleared()
        escritor.shutdown()
    }

}

/** Fase em que a partida se encontra */
enum class EstadoPartida {
    /** O mestre da equipe da vez ainda vai dar a dica */
    AGUARDANDO_DICA,
    /** A equipe da vez está escolhendo cartas */
    JOGANDO,
    /** A partida terminou */
    FINALIZADA
}

/** Motivo pelo qual a partida terminou */
enum class MotivoFim {
    /** A equipe perdedora revelou a carta do assassino (a toca) */
    ASSASSINO,

    /** A equipe vencedora encontrou todas as suas palavras */
    TODAS_AS_PALAVRAS
}