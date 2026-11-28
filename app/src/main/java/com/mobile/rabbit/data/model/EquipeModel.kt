package com.mobile.rabbit.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Representa uma das equipes participantes de uma partida.
 * @property [partidaId] Chave estrangeira da partida à qual esta equipe pertence.
 * @property [numero] Identificador numérico da equipe dentro da partida (`1` ou `2`).
 * @property [mestre] Nome do jogador definido como mestre das dicas (spymaster); vazio caso ainda não tenha sido escolhido.
 */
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