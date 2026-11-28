package com.mobile.rabbit.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Representa uma partida do jogo e seu estado geral de progresso.
 *
 * @property [dataInicio] Timestamp Unix (em milissegundos) de quando a partida foi iniciada.
 * @property [idioma] Idioma das palavras sorteadas para esta partida (ex: `"pt"`, `"en"`).
 * @property [equipeVencedora] Número da equipe vencedora (`1` ou `2`), ou `null` enquanto a partida estiver em andamento.
 * @property [senhaHash] Hash da senha de acesso para proteger a visão do mestre; vazio caso a partida não tenha senha.
 */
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