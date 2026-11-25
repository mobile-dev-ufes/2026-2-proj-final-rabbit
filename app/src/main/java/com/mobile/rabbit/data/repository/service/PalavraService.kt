package com.mobile.rabbit.data.repository.service

import com.google.firebase.firestore.FirebaseFirestore
import com.mobile.rabbit.data.repository.client.ClientFirestore
import com.mobile.rabbit.data.repository.entity.PalavrasEntity
import com.mobile.rabbit.utils.Constantes
import kotlinx.coroutines.tasks.await

/** Leitura das palavras do jogo no Firestore (equivale ao service do Retrofit). */
class PalavraService(private val firestore: FirebaseFirestore = ClientFirestore.getClientInstance()) {

    /**
     * Busca o documento de palavras de um idioma.
     *
     * @param language código do idioma ("pt" ou "en").
     * @return o documento, ou nulo se ele não existir.
     * @throws Exception se houver falha de rede ou de permissão.
     */
    suspend fun getPalavras(language: String): PalavrasEntity? =
        firestore.collection(Constantes.FIRESTORE.COLECAO_PALAVRAS)
            .document(language)
            .get()
            .await()
            .toObject(PalavrasEntity::class.java)
}