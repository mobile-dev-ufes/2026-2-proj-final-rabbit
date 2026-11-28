package com.mobile.rabbit.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.mobile.rabbit.data.model.CartaModel

/** Acesso às cartas do tabuleiro. */
@Dao
interface CartaDAO {

    /**
     * Insere uma lista de cartas no banco.
     * @param cartas Lista de cartas a serem inseridas.
     * @return Lista de IDs gerados.
     */
    @Insert
    fun insert(cartas: List<CartaModel>): List<Long>

    /**
     * Marca uma carta como revelada (revelada = 1).
     * @param cartaId Identificador único da carta no banco.
     * @return Número de linhas afetadas.
     */
    @Query("UPDATE carta SET revelada = 1 WHERE id = :id")
    fun reveal(id: Long): Int

    /**
     * Obtem o livedata da lista de cartas do tabuleiro.
     * @param partidaId Identificador da partida.
     * @return Lista de cartas do tabuleiro.
     */
    @Query("SELECT * FROM carta WHERE partida_id = :matchId ORDER BY posicao")
    fun getBoard(matchId: Long): LiveData<List<CartaModel>>

    /**
     * Obtem a lista de cartas do tabuleiro.
     * @param partidaId Identificador da partida.
     * @return Lista de cartas do tabuleiro.
     */
    @Query("SELECT * FROM carta WHERE partida_id = :matchId ORDER BY posicao")
    fun getBoardList(matchId: Long): List<CartaModel>
}