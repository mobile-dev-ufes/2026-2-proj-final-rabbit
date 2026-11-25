package com.mobile.rabbit.data.repository

import android.content.Context
import com.mobile.rabbit.data.database.AppDatabase
import com.mobile.rabbit.data.model.PalavraModel
import com.mobile.rabbit.data.model.entityToModel
import com.mobile.rabbit.data.repository.entity.PalavrasEntity
import com.mobile.rabbit.data.repository.service.PalavraService
import com.mobile.rabbit.utils.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject

/**
 * Repository das palavras do jogo.
 *
 * Ordem de busca: Room (cache) -> Firestore -> arquivos em assets.
 */
class PalavraRepository(
    private val context: Context,
    private val database: AppDatabase = AppDatabase.getInstance(context),
    private val service: PalavraService = PalavraService()
) {
    private val dao = database.palavraDao()

    /**
     * Devolve as palavras de um idioma.
     *
     * @param language código do idioma ("pt" ou "en").
     * @return [Resource.Success] com as palavras, [Resource.Empty] se o documento
     * existir sem palavras ou [Resource.Error] se todas as fontes falharem.
     */
    suspend fun getPalavras(language: String): Resource<List<String>> =
        withContext(Dispatchers.IO) {
            val cache = dao.getAll(language)
            if (cache.isNotEmpty()) return@withContext Resource.Success(cache)

            try {
                val entity = withTimeoutOrNull(TIMEOUT_MS) { service.getPalavras(language) }
                when {
                    entity == null -> useAssets(language, null)
                    entity.words.isEmpty() -> Resource.Empty
                    else -> {
                        save(language, entityToModel(entity, language))
                        Resource.Success(entity.words)
                    }
                }
            } catch (e: Exception) {
                useAssets(language, e)
            }
        }

    private fun useAssets(language: String, error: Throwable?): Resource<List<String>> {
        val local = readAssets(language)
        if (local.isEmpty()) return Resource.Error(error)
        save(language, entityToModel(PalavrasEntity(language, 0, local), language))
        return Resource.Success(local)
    }

    private fun save(language: String, palavras: List<PalavraModel>) {
        database.runInTransaction(Runnable {
            dao.deleteByLanguage(language)
            dao.insert(palavras)
        })
    }

    private fun readAssets(language: String): List<String> {
        val file = if (language == "pt") "words_pt_br.json" else "words_en.json"
        val json = context.assets.open(file).bufferedReader().use { it.readText() }
        val arr = JSONObject(json).getJSONArray("words")
        return List(arr.length()) { arr.getString(it) }
    }

    private companion object {
        const val TIMEOUT_MS = 8_000L
    }
}