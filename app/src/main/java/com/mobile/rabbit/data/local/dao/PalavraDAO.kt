package com.mobile.rabbit.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mobile.rabbit.data.model.PalavraModel

/** Acesso ao cache local das palavras do jogo. */
@Dao
interface PalavraDAO {

    /**
     * Obtem todas as palavras de um idioma.
     * @param language código do idioma ("pt" ou "en").
     * @return Lista de palavras.
     */
    @Query("SELECT texto FROM palavra WHERE idioma = :language")
    fun getAll(language: String): List<String>

    /**
     * Deleta todas as palavras de um idioma.
     * @param language código do idioma ("pt" ou "en").
     * @return Número de linhas afetadas.
     */
    @Query("DELETE FROM palavra WHERE idioma = :language")
    fun deleteByLanguage(language: String): Int

    /**
     * Insere uma lista de palavras no banco.
     * @param palavras Lista de palavras a serem inseridas.
     * @return Lista de IDs gerados.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(palavras: List<PalavraModel>): List<Long>
}