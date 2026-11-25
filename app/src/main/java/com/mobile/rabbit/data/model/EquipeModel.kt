package com.mobile.rabbit.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Equipe (1 ou 2) de uma partida. */
@Entity(tableName = "equipe")
data class EquipeModel(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,

    @ColumnInfo(name = "partida_id")
    val partidaId: Long,

    @ColumnInfo(name = "numero")
    val numero: Int,

    @ColumnInfo(name = "nome")
    val nome: String,

    @ColumnInfo(name = "mestre")
    val mestre: String = "",
)