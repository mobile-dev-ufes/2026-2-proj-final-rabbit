package com.mobile.rabbit.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.mobile.rabbit.data.model.PartidaModel

/** Acesso às partidas salvas no Room. */
@Dao
interface PartidaDAO {

    @Insert
    fun insert(partida: PartidaModel): Long

    @Update
    fun update(partida: PartidaModel): Int

    @Delete
    fun delete(partida: PartidaModel): Int

    @Query("UPDATE partida SET equipe_vencedora = :winner, finalizada = 1 WHERE id = :id")
    fun finish(id: Long, winner: Int): Int

    @Query("SELECT * FROM partida WHERE finalizada = 1 ORDER BY data_inicio DESC")
    fun getHistory(): LiveData<List<PartidaModel>>

    @Query(
        "SELECT * FROM partida WHERE finalizada = 1 AND equipe_vencedora = :winner " +
                "ORDER BY data_inicio DESC"
    )
    fun getByWinner(winner: Int): LiveData<List<PartidaModel>>

    @Query(
        "SELECT * FROM partida WHERE finalizada = 1 AND id IN " +
                "(SELECT partida_id FROM equipe WHERE nome LIKE '%' || :text || '%') " +
                "ORDER BY data_inicio DESC"
    )
    fun searchByTeam(text: String): LiveData<List<PartidaModel>>

    @Query("SELECT * FROM partida ORDER BY data_inicio DESC LIMIT 1")
    fun getLast(): PartidaModel?

    @Query("SELECT * FROM partida WHERE finalizada = 0 ORDER BY data_inicio DESC LIMIT 1")
    fun getEmAndamento(): PartidaModel?

    @Query("SELECT * FROM partida WHERE finalizada = 1 ORDER BY data_inicio DESC LIMIT 1")
    fun getFinalizada(): PartidaModel?
}