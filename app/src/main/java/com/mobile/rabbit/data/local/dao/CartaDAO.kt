package com.mobile.rabbit.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.mobile.rabbit.data.model.CartaModel

/** Acesso às cartas do tabuleiro. */
@Dao
interface CartaDAO {

    @Insert
    fun insert(cartas: List<CartaModel>): List<Long>

    @Query("UPDATE carta SET revelada = 1 WHERE id = :id")
    fun reveal(id: Long): Int

    @Query("SELECT * FROM carta WHERE partida_id = :matchId ORDER BY posicao")
    fun getBoard(matchId: Long): LiveData<List<CartaModel>>

    @Query("SELECT * FROM carta WHERE partida_id = :matchId ORDER BY posicao")
    fun getBoardList(matchId: Long): List<CartaModel>
}