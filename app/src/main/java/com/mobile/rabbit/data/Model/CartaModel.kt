package com.mobile.rabbit.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.mobile.rabbit.data.Model.CorCarta

/** Carta do tabuleiro 5x5; `posicao` vai de 0 a 24. */
@Entity(tableName = "carta")
data class CartaModel(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,

    @ColumnInfo(name = "partida_id")
    val partidaId: Long,

    @ColumnInfo(name = "posicao")
    val posicao: Int,

    @ColumnInfo(name = "palavra")
    val palavra: String,

    @ColumnInfo(name = "cor")
    val cor: CorCarta,

    @ColumnInfo(name = "revelada")
    val revelada: Boolean = false,
)