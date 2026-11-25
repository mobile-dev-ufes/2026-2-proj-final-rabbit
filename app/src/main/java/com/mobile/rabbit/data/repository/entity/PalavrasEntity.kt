package com.mobile.rabbit.data.repository.entity

/**
 * Documento de `palavras/{idioma}` no Firestore.
 *
 * Os valores padrão são necessários para o Firestore conseguir montar o objeto.
 */
data class PalavrasEntity(
    val lang: String = "",
    val version: Long = 0,
    val words: List<String> = emptyList()
)