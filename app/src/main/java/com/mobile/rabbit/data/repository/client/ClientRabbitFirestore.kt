package com.mobile.rabbit.data.repository.client

import com.google.firebase.firestore.FirebaseFirestore

/**
 * Gerencia a instância singleton do cliente [FirebaseFirestore] utilizada pelos repositórios remotos.
 */
class ClientRabbitFirestore {
    companion object {
        private lateinit var INSTANCE: FirebaseFirestore

        /**
         * Obtém a instância única do [FirebaseFirestore], inicializando-a de forma preguiçosa (lazy) na primeira chamada.
         * @return Instância configurada do [FirebaseFirestore].
         */
        fun getClientInstance(): FirebaseFirestore {
            if (!::INSTANCE.isInitialized) {
                INSTANCE = FirebaseFirestore.getInstance()
            }
            return INSTANCE
        }
    }
}