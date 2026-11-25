package com.mobile.rabbit.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Uma partida do jogo; `equipeVencedora` é nula enquanto ela não termina. */
@Entity(tableName = "partida")
data class PartidaModel(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,

    @ColumnInfo(name = "data_inicio")
    val dataInicio: Long,

    @ColumnInfo(name = "idioma")
    val idioma: String,

    @ColumnInfo(name = "equipe_vencedora")
    val equipeVencedora: Int? = null,

    @ColumnInfo(name = "finalizada")
    val finalizada: Boolean = false,

    @ColumnInfo(name = "senha_hash")
    val senhaHash: String = "",
)