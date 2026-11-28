package com.mobile.rabbit.view.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.liveData
import androidx.lifecycle.map
import androidx.lifecycle.switchMap
import com.mobile.rabbit.data.model.CorCarta
import com.mobile.rabbit.data.model.PartidaModel
import com.mobile.rabbit.data.repository.PartidaRepository
import com.mobile.rabbit.utils.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay

/**
 * Dados prontos para exibir um card do Histórico.
 *
 * Convenção única no app: equipe 1 é a laranja e equipe 2 é a verde, tanto
 * nas rodadas (`RodadaModel.equipe`) quanto na partida (`equipeVencedora`).
 */
data class HistoryItem(
    val partida: PartidaModel,
    val nomeLaranja: String,
    val nomeVerde: String,
    val rodadas: Int,
    val acertosLaranja: Int,
    val acertosVerde: Int,
    val assassinoRevelado: Boolean,
)

/** Busca e filtro atuais da tela de Histórico. */
private data class Filtro(val texto: String = "", val vencedora: Int? = null)

/** ViewModel do Histórico: aplica busca e filtro e monta os itens dos cards. */
class HistoricoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PartidaRepository(application)
    private val filtro = MutableLiveData(Filtro())
    private val _delay : Long = 100

    /** Partidas finalizadas que atendem à busca e ao filtro, como [Resource]. */
    val partidas: LiveData<Resource<List<HistoryItem>>> = filtro.switchMap { f ->
        liveData(Dispatchers.IO) {
            emit(Resource.Loading)
            delay(_delay)

            val base = if (f.texto.isBlank()) { repository.getHistorico() }
            else { repository.buscarHistoricoPorEquipe(f.texto.trim()) }

            emitSource(base.map { lista -> montar(lista, f.vencedora) })
        }
    }

    /**
     * Monta a lista de itens do histórico a partir de uma lista de partidas.
     * @param [lista] a lista de partidas a converter.
     * @param [vencedora] a equipe vencedora a filtrar.
     * @return a lista de itens do histórico.
     */
    private fun montar(lista: List<PartidaModel>, vencedora: Int?): Resource<List<HistoryItem>> =
        try {
            val itens = lista
                .filter { vencedora == null || it.equipeVencedora == vencedora }
                .map(::montarItem)
            if (itens.isEmpty()) Resource.Empty else Resource.Success(itens)
        } catch (e: Exception) {
            Resource.Error(e)
        }

    /**
     * Monta um item do histórico a partir de uma partida.
     * @param [partida] a partida a converter.
     * @return o item do histórico.
     */
    private fun montarItem(partida: PartidaModel): HistoryItem {
        val equipes = repository.getEquipes(partida.id).sortedBy { it.numero }
        val rodadas = repository.getRodadas(partida.id)
        val cartas = repository.getTabuleiro(partida.id)
        return HistoryItem(
            partida = partida,
            nomeLaranja = equipes.getOrNull(0)?.nome.orEmpty(),
            nomeVerde = equipes.getOrNull(1)?.nome.orEmpty(),
            rodadas = rodadas.size,
            acertosLaranja = rodadas.sumOf { r ->
                if (r.equipe == 1) r.acertos else r.acertosAdversario
            },
            acertosVerde = rodadas.sumOf { r ->
                if (r.equipe == 2) r.acertos else r.acertosAdversario
            },
            assassinoRevelado = cartas.any { it.revelada && it.cor == CorCarta.ASSASSINO },
        )
    }

    /**
     * Define o texto da busca por nome de equipe.
     * @param [texto] o texto a procurar.
     */
    fun buscar(texto: String) {
        filtro.value = (filtro.value ?: Filtro()).copy(texto = texto)
    }

    /**
     * Define o filtro por vencedora.
     * @param [equipe] 1 (laranja), 2 (verde) ou nulo para todas.
     */
    fun filtrarPorVencedora(equipe: Int?) {
        filtro.value = (filtro.value ?: Filtro()).copy(vencedora = equipe)
    }

    /**
     * Refaz a consulta com a busca e o filtro atuais.
     */
    fun recarregar() {
        filtro.value = filtro.value
    }


}