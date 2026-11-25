package com.mobile.rabbit.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mobile.rabbit.data.model.PalavraModel

/** Acesso ao cache local das palavras do jogo. */
@Dao
interface PalavraDAO {

    @Query("SELECT texto FROM palavra WHERE idioma = :language")
    fun getAll(language: String): List<String>

    @Query("DELETE FROM palavra WHERE idioma = :language")
    fun deleteByLanguage(language: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(palavras: List<PalavraModel>): List<Long>
}