package com.mobile.rabbit.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import com.mobile.rabbit.data.local.entity.PalavrasEntity

/**
 * Representa uma palavra disponível para o jogo armazenada em cache local (sincronizada a partir do Firestore).
 * A chave primária composta é formada por [idioma] e [texto].
 * @property [idioma] Código do idioma da palavra (ex: `"pt"`, `"en"`).
 */
@Entity(tableName = "palavra", primaryKeys = ["idioma", "texto"])
data class PalavraModel(
    @ColumnInfo(name = "idioma")
    val idioma: String,

    @ColumnInfo(name = "texto")
    val texto: String,
)

/**
 * Converte um documento de palavras vindo do Firestore em uma lista de registros persistíveis no Room.
 * @param entity Documento remoto contendo a lista bruta de palavras.
 * @param language Código do idioma que será associado a todas as palavras convertidas.
 * @return Lista de [PalavraModel] prontas para inserção no banco local.
 */
fun entityToModel(entity: PalavrasEntity, language: String): List<PalavraModel> =
    entity.words.map { PalavraModel(idioma = language, texto = it) }