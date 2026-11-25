package com.mobile.rabbit.data.repository.service

import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.mobile.rabbit.data.repository.client.ClientRabbitFirestore
import com.mobile.rabbit.utils.Constantes

/** Leitura das palavras do jogo no Firestore (equivale ao service do Retrofit). */
class PalavraService(private val firestore: FirebaseFirestore = ClientRabbitFirestore.getClientInstance()) {

    /**
     * Busca o documento de palavras de um idioma.
     *
     * @param language código do idioma ("pt" ou "en").
     * @return a tarefa que entrega o documento, que pode não existir.
     */
    fun getPalavras(language: String): Task<DocumentSnapshot> =
        firestore.collection(Constantes.FIRESTORE.COLECAO_PALAVRAS)
            .document(language)
            .get()
}