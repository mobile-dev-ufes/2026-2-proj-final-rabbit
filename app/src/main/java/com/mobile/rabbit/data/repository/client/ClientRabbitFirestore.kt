package com.mobile.rabbit.data.repository.client

import com.google.firebase.firestore.FirebaseFirestore

/** Singleton do cliente do Firestore (mesmo padrão do cliente do Retrofit). */
class ClientRabbitFirestore {
    companion object {
        private lateinit var INSTANCE: FirebaseFirestore

        /** Devolve a única instância do Firestore, criando-a na primeira chamada. */
        fun getClientInstance(): FirebaseFirestore {
            if (!::INSTANCE.isInitialized) {
                INSTANCE = FirebaseFirestore.getInstance()
            }
            return INSTANCE
        }
    }
}