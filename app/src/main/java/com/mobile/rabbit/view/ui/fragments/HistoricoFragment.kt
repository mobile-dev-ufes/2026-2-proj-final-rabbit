package com.mobile.rabbit.view.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.mobile.rabbit.R
import com.mobile.rabbit.databinding.FragmentHistoricoBinding
import com.mobile.rabbit.utils.Resource
import com.mobile.rabbit.view.adapter.HistoricoAdapter
import com.mobile.rabbit.view.ui.configurarCabecalho
import com.mobile.rabbit.view.ui.voltar
import com.mobile.rabbit.view.viewmodel.HistoricoViewModel
import com.mobile.rabbit.view.viewmodel.HistoryItem

/**
 * Tela do histórico de partidas, usada nos dois fluxos (preparação e partida).
 *
 * Lista as partidas finalizadas, com busca por nome de equipe e filtro por vencedora,
 * tratando os estados de carregando, vazio e erro.
 */
class HistoricoFragment : Fragment() {

    private var _binding: FragmentHistoricoBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HistoricoViewModel by viewModels()
    private val adapter = HistoricoAdapter()

    /** Filtro de vencedora atual: 1 (laranja), 2 (verde) ou nulo (todas). */
    private var filtroAtual: Int? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoricoBinding.inflate(inflater, container, false)
        return binding.root
    }

    /**
     * Liga a seta, a busca, os filtros, o botão de tentar novamente e observa a lista.
     *
     * @param view view raiz do Fragment.
     * @param savedInstanceState estado salvo do Fragment, se existir.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        configurarCabecalho(binding.cabecalho, R.string.history_title)
        binding.recyclerPartidas.adapter = adapter

        binding.searchInput.doAfterTextChanged { viewModel.buscar(it?.toString().orEmpty()) }
        binding.retryButton.setOnClickListener { viewModel.recarregar() }

        binding.filterAll.setOnClickListener { aplicarFiltro(null, binding.filterAll) }
        binding.filterOrange.setOnClickListener { aplicarFiltro(1, binding.filterOrange) }
        binding.filterGreen.setOnClickListener { aplicarFiltro(2, binding.filterGreen) }

        viewModel.partidas.observe(viewLifecycleOwner) { mostrar(it) }
    }

    /**
     * Destaca o filtro escolhido e pede a lista filtrada à ViewModel.
     *
     * @param equipe 1 (laranja), 2 (verde) ou nulo para todas.
     * @param selecionado chip que foi tocado.
     */
    private fun aplicarFiltro(equipe: Int?, selecionado: TextView) {
        filtroAtual = equipe
        listOf(binding.filterAll, binding.filterOrange, binding.filterGreen).forEach { chip ->
            val ativo = chip == selecionado
            chip.setBackgroundResource(
                if (ativo) R.drawable.bg_filter_selected else R.drawable.bg_filter
            )
            chip.setTextColor(
                ContextCompat.getColor(
                    requireContext(), if (ativo) R.color.background else R.color.on_background
                )
            )
        }
        viewModel.filtrarPorVencedora(equipe)
    }

    /**
     * Mostra só a view correspondente ao estado atual da lista.
     *
     * @param estado carregando, vazio, erro ou sucesso com os cards.
     */
    private fun mostrar(estado: Resource<List<HistoryItem>>) {
        binding.loadingGroup.visibility = if (estado is Resource.Loading) View.VISIBLE else View.GONE
        binding.errorGroup.visibility = if (estado is Resource.Error) View.VISIBLE else View.GONE
        binding.recyclerPartidas.visibility =
            if (estado is Resource.Success) View.VISIBLE else View.INVISIBLE

        val filtrando = binding.searchInput.text.isNotBlank() || filtroAtual != null
        binding.emptyText.text = getString(
            if (filtrando) R.string.history_empty_search else R.string.history_empty
        )
        binding.emptyText.visibility = if (estado is Resource.Empty) View.VISIBLE else View.GONE

        val total = (estado as? Resource.Success)?.data?.size ?: 0
        binding.countText.text =
            resources.getQuantityString(R.plurals.history_results_found, total, total)

        if (estado is Resource.Success) adapter.submitList(estado.data)
    }

    override fun onDestroyView() {
        binding.recyclerPartidas.adapter = null
        super.onDestroyView()
        _binding = null
    }
}