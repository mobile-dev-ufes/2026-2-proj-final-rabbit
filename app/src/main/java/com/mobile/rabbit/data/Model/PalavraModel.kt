package com.mobile.rabbit.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import com.mobile.rabbit.data.repository.entity.PalavrasEntity

/** Palavra do jogo guardada localmente (cópia do Firestore). */
@Entity(tableName = "palavra", primaryKeys = ["idioma", "texto"])
data class PalavraModel(
    @ColumnInfo(name = "idioma")
    val idioma: String,

    @ColumnInfo(name = "texto")
    val texto: String,
)

/** Converte o documento do Firestore nas linhas que o Room vai guardar. */
fun entityToModel(entity: PalavrasEntity, language: String): List<PalavraModel> =
    entity.words.map { PalavraModel(idioma = language, texto = it) }