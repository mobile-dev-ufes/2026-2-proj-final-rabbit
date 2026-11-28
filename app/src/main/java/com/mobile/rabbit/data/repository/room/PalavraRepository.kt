package com.mobile.rabbit.data.repository

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.mobile.rabbit.data.local.database.AppDatabase
import com.mobile.rabbit.data.model.PalavraModel
import com.mobile.rabbit.data.model.entityToModel
import com.mobile.rabbit.data.local.entity.PalavrasEntity
import com.mobile.rabbit.data.repository.service.PalavraService
import com.mobile.rabbit.utils.Resource

/**
 * Repositório responsável pelo fornecimento e sincronização das palavras do jogo,
 * caso ainda não tenha sido requisitado as palavras do [database]
 * @param [context] Contexto da aplicação.
 * @param [database] Instância do [AppDatabase].
 * @param [service] Serviço remoto de acesso ao Firestore.
 */
class PalavraRepository(
    context: Context,
    private val database: AppDatabase = AppDatabase.getDatabase(context),
    private val service: PalavraService = PalavraService()
) {
    private val dao = database.palavraDao()
    private val handler = Handler(Looper.getMainLooper())

    /**
     * Obtém a lista de palavras disponíveis para um idioma. Se a lista já tiver sisdo requisitada e está em memória, não faz request de novo
     * @param language Código do idioma desejado (ex: `"pt"` ou `"en"`).
     * @return [LiveData] contendo [Resource.Success] com as palavras, [Resource.Empty] se o
     * documento remoto não possuir palavras, ou [Resource.Error] em caso de falha ou timeout.
     */
    fun getPalavras(language: String): LiveData<Resource<List<String>>> {
        val result = MutableLiveData<Resource<List<String>>>()

        val cache = dao.getAll(language)
        if (cache.isNotEmpty()) {
            result.value = Resource.Success(cache)
            return result
        }

        result.value = Resource.Loading

        // Só a primeira fonte a responder (rede, falha ou timeout) vale.
        var finished = false
        lateinit var timeout: Runnable

        fun finish(value: Resource<List<String>>) {
            if (finished) return
            finished = true
            handler.removeCallbacks(timeout)
            result.value = value
        }

        timeout = Runnable { finish(Resource.Error(null)) }
        handler.postDelayed(timeout, TIMEOUT_MS)

        service.getPalavras(language)
            .addOnSuccessListener { snapshot ->
                if (finished) return@addOnSuccessListener
                val entity = snapshot.toObject(PalavrasEntity::class.java)
                when {
                    entity == null || entity.words.isEmpty() -> finish(Resource.Empty)
                    else -> try {
                        save(language, entityToModel(entity, language))
                        finish(Resource.Success(entity.words))
                    } catch (e: Exception) {
                        finish(Resource.Error(e))
                    }
                }
            }
            .addOnFailureListener { erro -> finish(Resource.Error(erro)) }

        return result
    }

    /**
     * Salva uma lista de palavras em cache local.
     * @param [language] Código do idioma das palavras.
     * @param [palavras] Lista de palavras a serem salvas.
     */
    private fun save(language: String, palavras: List<PalavraModel>) {
        database.runInTransaction(Runnable {
            dao.deleteByLanguage(language)
            dao.insert(palavras)
        })
    }

    private companion object {
        const val TIMEOUT_MS = 8_000L
    }
}