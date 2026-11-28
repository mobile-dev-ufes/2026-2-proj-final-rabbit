package com.mobile.rabbit.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Representa uma rodada de uma partida, registrando a dica dada pelo mestre e o desempenho dos palpites.
 * @property [partidaId] Chave estrangeira da partida à qual esta rodada pertence.
 * @property [equipe] Número da equipe que está jogando o turno: `1` (laranja) ou `2` (verde).
 * @property [numero] Número sequencial da rodada dentro da partida (iniciando em `1`).
 * @property [palpitesPermitidos] Quantidade máxima de palpites que a equipe pode fazer neste turno.
 * @property [acertos] Quantidade de cartas da própria equipe reveladas corretamente na rodada.
 * @property [acertosAdversario] Quantidade de cartas da equipe adversária reveladas por engano durante a rodada.
 */
@Entity(tableName = "rodada")
data class RodadaModel(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,

    @ColumnInfo(name = "partida_id")
    val partidaId: Long,

    @ColumnInfo(name = "equipe")
    val equipe: Int,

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