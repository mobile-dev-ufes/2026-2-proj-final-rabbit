package com.mobile.rabbit.data.remote

import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Leitura das palavras do jogo no Firestore.
 *
 * @param firestore cliente do Firestore; por padrão, a instância compartilhada do app.
 */
class PalavrasRemoteSource(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    /**
     * Busca as palavras de um idioma.
     *
     * @param idioma código do idioma ("pt" ou "en").
     * @return a tarefa que entrega a lista de palavras, vazia se o documento não existir. A
     * tarefa falha se houver problema de rede ou de permissão.
     */
    fun buscar(idioma: String): Task<List<String>> =
        firestore.collection(COLECAO).document(idioma).get().continueWith { tarefa ->
            (tarefa.result.get(CAMPO_PALAVRAS) as? List<*>)
                ?.filterIsInstance<String>()
                .orEmpty()
        }

    private companion object {
        const val COLECAO = "palavras"
        const val CAMPO_PALAVRAS = "words"
    }
}