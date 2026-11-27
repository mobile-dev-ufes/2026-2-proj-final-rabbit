package com.mobile.rabbit.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.mobile.rabbit.data.model.RodadaModel

/** Acesso às rodadas, incluindo os dados do gráfico de acertos. */
@Dao
interface RodadaDAO {

    @Insert
    fun insert(rodada: RodadaModel): Long

    @Query("UPDATE rodada SET acertos = :hits WHERE id = :id")
    fun updateHits(id: Long, hits: Int): Int

    @Query("UPDATE rodada SET acertos_adversario = :hits WHERE id = :id")
    fun updateOpponentHits(id: Long, hits: Int): Int

    @Query("SELECT * FROM rodada WHERE partida_id = :matchId ORDER BY numero")
    fun getByMatch(matchId: Long): LiveData<List<RodadaModel>>

    @Query("SELECT * FROM rodada WHERE partida_id = :matchId ORDER BY numero DESC LIMIT 1")
    fun getLastByMatch(matchId: Long): RodadaModel?

    @Query("SELECT * FROM rodada WHERE partida_id = :matchId ORDER BY numero")
    fun getListByMatch(matchId: Long): List<RodadaModel>
}