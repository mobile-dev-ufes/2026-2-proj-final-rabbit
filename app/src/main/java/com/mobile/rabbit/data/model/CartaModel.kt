package com.mobile.rabbit.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Representa uma carta no tabuleiro 5x5 de uma partida (estilo Codenames).
 * @property [partidaId] Chave estrangeira da partida à qual esta carta pertence.
 * @property [posicao] Índice da carta no grid, variando de 0 (canto superior esquerdo) a 24 (inferior direito).
 * @property [revelada] Indica se a carta já foi virada pelos jogadores durante a rodada.
 */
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