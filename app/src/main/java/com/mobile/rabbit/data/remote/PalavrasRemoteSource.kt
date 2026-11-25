package com.mobile.rabbit.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class PalavrasRemoteSource(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    /**
     * Busca as palavras de um idioma.
     *
     * @param idioma código do idioma ("pt" ou "en").
     * @return a lista de palavras, ou vazia se o documento não existir.
     * @throws Exception se houver falha de rede ou de permissão.
     */
    suspend fun buscar(idioma: String): List<String> {
        val doc = firestore.collection(COLECAO).document(idioma).get().await()
        return (doc.get(CAMPO_PALAVRAS) as? List<*>)
            ?.filterIsInstance<String>()
            .orEmpty()
    }

    private companion object {
        const val COLECAO = "palavras"
        const val CAMPO_PALAVRAS = "words"
    }
}