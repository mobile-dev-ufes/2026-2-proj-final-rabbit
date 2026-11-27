package com.mobile.rabbit.data.repository

import android.content.Context
import androidx.lifecycle.LiveData
import com.mobile.rabbit.data.local.database.AppDatabase
import com.mobile.rabbit.data.model.CartaModel
import com.mobile.rabbit.data.model.EquipeModel
import com.mobile.rabbit.data.model.PartidaModel
import com.mobile.rabbit.data.model.RodadaModel

/**
 * Repositório unificado responsável por gerir partidas, equipes,
 * cartas do tabuleiro e rodadas no banco de dados local (Room).
 * Isola o acesso aos DAOs das ViewModels e garante operações atômicas
 * na criação de novas partidas.
 */
class PartidaRepository(
    context: Context,
    private val database: AppDatabase = AppDatabase.getDatabase(context)
) {
    private val partidaDao = database.partidaDao()
    private val equipeDao = database.equipeDao()
    private val cartaDao = database.cartaDao()
    private val rodadaDao = database.rodadaDao()

    // =========================================================================
    // 1. CRIAÇÃO E GERENCIAMENTO DA PARTIDA
    // =========================================================================

    /**
     * Inicia uma nova partida de forma atômica, salvando a partida, as duas
     * equipes e as 25 cartas sorteadas vinculadas ao ID gerado.
     * @param partida Dados iniciais da partida.
     * @param equipes Lista contendo as duas equipes participantes.
     * @param cartas Lista com as 25 cartas sorteadas para o tabuleiro.
     * @return O ID da partida recém-criada no banco local.
     */
    fun iniciarPartida(
        partida: PartidaModel,
        equipes: List<EquipeModel>,
        cartas: List<CartaModel>
    ): Long {
        var partidaId = 0L
        database.runInTransaction {
            partidaId = partidaDao.insert(partida)

            val equipesVinculadas = equipes.map { it.copy(partidaId = partidaId) }
            equipeDao.insert(equipesVinculadas)

            val cartasVinculadas = cartas.map { it.copy(partidaId = partidaId) }
            cartaDao.insert(cartasVinculadas)
        }
        return partidaId
    }

    /**
     * Atualiza os dados gerais de uma partida.
     * @param partida Objeto [PartidaModel] atualizado.
     * @return Número de linhas afetadas.
     */
    fun atualizarPartida(partida: PartidaModel): Int {
        return partidaDao.update(partida)
    }

    /**
     * Marca uma partida como finalizada e registra a equipe vencedora.
     * @param partidaId Identificador da partida.
     * @param equipeVencedora Número da equipe vencedora (ex.: 1 ou 2).
     * @return Número de linhas afetadas.
     */
    fun finalizarPartida(partidaId: Long, equipeVencedora: Int): Int {
        return partidaDao.finish(partidaId, equipeVencedora)
    }

    /**
     * Remove uma partida do histórico local.
     * @param partida Partida a ser excluída.
     * @return Número de linhas afetadas.
     */
    fun excluirPartida(partida: PartidaModel): Int {
        return partidaDao.delete(partida)
    }

    /**
     * Retorna a partida mais recente salva no banco.
     * Usado tanto para retomada de partida em andamento quanto pelo Widget.
     * @return A última [PartidaModel] registrada ou `null` se não houver partidas.
     */
    fun getUltimaPartida(): PartidaModel? {
        return partidaDao.getLast()
    }

    /**
     * Retorna a partida mais recente em andamento
     * @return A última [PartidaModel] registrada ou `null` se não houver partidas.
     */
    fun getEmAndamento(): PartidaModel? {
        return partidaDao.getEmAndamento()
    }

    /**
     * Retorna a partida mais recente finalizada
     * @return A última [PartidaModel] registrada ou `null` se não houver partidas.
     */
    fun getFinalizada(): PartidaModel? {
        return partidaDao.getFinalizada()
    }


    /**
     * Observa todas as partidas já finalizadas ordenadas da mais recente para a mais antiga.
     */
    fun getHistorico(): LiveData<List<PartidaModel>> {
        return partidaDao.getHistory()
    }

    /**
     * Filtra as partidas finalizadas pelo número da equipe vencedora.
     * @param equipeVencedora Número da equipe vencedora.
     */
    fun filtrarHistoricoPorVencedor(equipeVencedora: Int): LiveData<List<PartidaModel>> {
        return partidaDao.getByWinner(equipeVencedora)
    }

    /**
     * Busca partidas finalizadas onde o nome de uma das equipes contenha o texto informado.
     * @param texto Termo digitado na busca.
     */
    fun buscarHistoricoPorEquipe(texto: String): LiveData<List<PartidaModel>> {
        return partidaDao.searchByTeam(texto)
    }

    // =========================================================================
    // 3. EQUIPES DA PARTIDA
    // =========================================================================

    /**
     * Observa de forma reativa as equipes de uma partida ordenadas pelo número.
     * @param partidaId Identificador da partida.
     */
    fun observarEquipes(partidaId: Long): LiveData<List<EquipeModel>> {
        return equipeDao.getByMatch(partidaId)
    }

    /**
     * Retorna de forma síncrona as equipes de uma partida (útil para retomada e Widget).
     * @param partidaId Identificador da partida.
     */
    fun getEquipes(partidaId: Long): List<EquipeModel> {
        return equipeDao.getListByMatch(partidaId)
    }

    // =========================================================================
    // 4. CARTAS DO TABULEIRO E GABARITO
    // =========================================================================

    /**
     * Observa as 25 cartas do tabuleiro ordenadas pela posição (0 a 24).
     * @param partidaId Identificador da partida.
     */
    fun observarTabuleiro(partidaId: Long): LiveData<List<CartaModel>> {
        return cartaDao.getBoard(partidaId)
    }

    /**
     * Retorna de forma síncrona as cartas do tabuleiro (útil para retomada de partida e PDF).
     * @param partidaId Identificador da partida.
     */
    fun getTabuleiro(partidaId: Long): List<CartaModel> {
        return cartaDao.getBoardList(partidaId)
    }

    /**
     * Marca uma carta específica como revelada (`revelada = 1`).
     * @param cartaId Identificador único da carta no banco.
     * @return Número de linhas afetadas.
     */
    fun revelarCarta(cartaId: Long): Int {
        return cartaDao.reveal(cartaId)
    }

    // =========================================================================
    // 5. RODADAS E GRÁFICO DE ACERTOS
    // =========================================================================

    /**
     * Registra uma nova rodada (dica e palpites) na partida.
     *
     * @param rodada Dados da rodada iniciada.
     * @return O ID da rodada criada.
     */
    fun registrarRodada(rodada: RodadaModel): Long {
        return rodadaDao.insert(rodada)
    }

    /**
     * Atualiza a quantidade de acertos obtidos em uma rodada específica.
     * @param rodadaId Identificador da rodada.
     * @param acertos Total de acertos computados na rodada.
     * @return Número de linhas afetadas.
     */
    fun atualizarAcertosRodada(rodadaId: Long, acertos: Int): Int {
        return rodadaDao.updateHits(rodadaId, acertos)
    }

    /**
     * Atualiza a quantidade de acertos concedidos ao adversário em uma rodada específica.
     * @param rodadaId Identificador da rodada.
     * @param acertos Total de acertos do adversário na rodada.
     * @return Número de linhas afetadas.
     */
    fun atualizarAcertosAdversarioRodada(rodadaId: Long, acertos: Int): Int {
        return rodadaDao.updateOpponentHits(rodadaId, acertos)
    }

    /**
     * Observa todas as rodadas de uma partida ordenadas pelo número.
     * Alimenta o gráfico de acertos por rodada na tela de Resultados.
     * @param partidaId Identificador da partida.
     */
    fun observarRodadas(partidaId: Long): LiveData<List<RodadaModel>> {
        return rodadaDao.getByMatch(partidaId)
    }

    /**
     * Retorna a última rodada registrada de uma partida.
     * Usado para retomada automática caso o app seja fechado no meio do turno.
     * @param partidaId Identificador da partida.
     */
    fun getUltimaRodada(partidaId: Long): RodadaModel? {
        return rodadaDao.getLastByMatch(partidaId)
    }

    // PartidaRepository
    /**
     * Retorna de forma síncrona as rodadas de uma partida (usado no card do Histórico).
     * @param partidaId Identificador da partida.
     */
    fun getRodadas(partidaId: Long): List<RodadaModel> {
        return rodadaDao.getListByMatch(partidaId)
    }
}