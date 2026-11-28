package com.mobile.rabbit.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.mobile.rabbit.data.model.RodadaModel

/** Acesso às rodadas, incluindo os dados do gráfico de acertos. */
@Dao
interface RodadaDAO {

    /**
     * Insere uma nova rodada no banco.
     * @param rodada Dados da nova rodada.
     * @return ID gerado da rodada.
     */
    @Insert
    fun insert(rodada: RodadaModel): Long

    /**
     * Atualiza o número de acertos da rodada do time que jogou.
     * @param id ID da rodada.
     * @param hits Número de acertos.
     * @return Número de linhas afetadas.
     */
    @Query("UPDATE rodada SET acertos = :hits WHERE id = :id")
    fun updateHits(id: Long, hits: Int): Int

    /**
     * Atualiza o número de acertos do adversário da rodada.
     * @param id ID da rodada.
     * @param hits Número de acertos.
     * @return Número de linhas afetadas.
     */
    @Query("UPDATE rodada SET acertos_adversario = :hits WHERE id = :id")
    fun updateOpponentHits(id: Long, hits: Int): Int

    /**
     * Obtem o livedata da lista de rodadas de uma partida.
     * @param partidaId Identificador da partida.
     * @return Lista de rodadas da partida.
     */
    @Query("SELECT * FROM rodada WHERE partida_id = :matchId ORDER BY numero")
    fun getByMatch(matchId: Long): LiveData<List<RodadaModel>>

    /**
     * Obtem a ultima rodada de uma partida, se existir.
     * @param partidaId Identificador da partida.
     * @return Lista de rodadas da partida.
     */
    @Query("SELECT * FROM rodada WHERE partida_id = :matchId ORDER BY numero DESC LIMIT 1")
    fun getLastByMatch(matchId: Long): RodadaModel?

    /**
     * Obtem a lista de rodadas de uma partida.
     * @param partidaId Identificador da partida.
     * @return Lista de rodadas da partida.
     */
    @Query("SELECT * FROM rodada WHERE partida_id = :matchId ORDER BY numero")
    fun getListByMatch(matchId: Long): List<RodadaModel>
}