package com.mobile.rabbit.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity

/** Palavra do jogo guardada localmente (cópia do Firestore). */
@Entity(tableName = "palavra", primaryKeys = ["idioma", "texto"])
data class PalavraModel(
    @ColumnInfo(name = "idioma")
    val idioma: String,

    @ColumnInfo(name = "texto")
    val texto: String,
)