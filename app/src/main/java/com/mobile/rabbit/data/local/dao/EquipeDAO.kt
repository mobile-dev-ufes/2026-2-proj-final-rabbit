package com.mobile.rabbit.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.mobile.rabbit.data.model.EquipeModel

/** Acesso às equipes das partidas. */
@Dao
interface EquipeDAO {
    /**
     * Insere uma lista de equipes no banco.
     * @param equipes Lista de equipes a serem inseridas.
     * @return Lista de IDs gerados.
     */
    @Insert
    fun insert(equipes: List<EquipeModel>): List<Long>

    /**
     * Obtem o livedata da lista de equipes de uma partida.
     * @param partidaId Identificador da partida.
     * @return Lista de equipes da partida (sempre 2)
     */
    @Query("SELECT * FROM equipe WHERE partida_id = :matchId ORDER BY numero")
    fun getByMatch(matchId: Long): LiveData<List<EquipeModel>>

    /**
     * Obtem a lista de equipes de uma partida.
     * @param partidaId Identificador da partida.
     * @return Lista de equipes da partida (sempre 2)
     */
    @Query("SELECT * FROM equipe WHERE partida_id = :matchId ORDER BY numero")
    fun getListByMatch(matchId: Long): List<EquipeModel>
}