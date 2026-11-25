package com.mobile.rabbit.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.mobile.rabbit.data.model.EquipeModel

/** Acesso às equipes das partidas. */
@Dao
interface EquipeDAO {

    @Insert
    fun insert(equipes: List<EquipeModel>): List<Long>

    @Query("SELECT * FROM equipe WHERE partida_id = :matchId ORDER BY numero")
    fun getByMatch(matchId: Long): LiveData<List<EquipeModel>>

    @Query("SELECT * FROM equipe WHERE partida_id = :matchId ORDER BY numero")
    fun getListByMatch(matchId: Long): List<EquipeModel>
}