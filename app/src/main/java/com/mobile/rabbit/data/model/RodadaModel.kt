package com.mobile.rabbit.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Rodada de uma partida: a dica do espião e os acertos (usados no gráfico). */
@Entity(tableName = "rodada")
data class RodadaModel(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,

    @ColumnInfo(name = "partida_id")
    val partidaId: Long,

    @ColumnInfo(name = "equipe")
    val equipe: Int, // equipe q vai jogar (do arquivo de constantes 0 ou 1

    @ColumnInfo(name = "numero")
    val numero: Int,

    @ColumnInfo(name = "dica")
    val dica: String,

    @ColumnInfo(name = "palpites_permitidos")
    val palpitesPermitidos: Int,

    @ColumnInfo(name = "acertos")
    val acertos: Int = 0,

    @ColumnInfo(name = "acertos_adversario")
    val acertosAdversario: Int = 0,
)