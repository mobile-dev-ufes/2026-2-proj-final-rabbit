package com.mobile.rabbit.data.local.entity

/**
 * Documento de `palavras/{idioma}` no Firestore.
 * @param lang código do idioma ("pt" ou "en").
 * @param version número da versão do documento.
 * @param words lista de palavras.
 */
data class PalavrasEntity(
    val lang: String = "",
    val version: Long = 0,
    val words: List<String> = emptyList()
)