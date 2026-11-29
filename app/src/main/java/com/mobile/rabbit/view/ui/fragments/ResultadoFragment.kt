package com.mobile.rabbit.view.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.mobile.rabbit.R
import com.mobile.rabbit.databinding.FragmentResultadoBinding
import com.mobile.rabbit.export.ArquivosPdf
import com.mobile.rabbit.export.ConteudoPdf
import com.mobile.rabbit.view.ui.PartidaActivity
import com.mobile.rabbit.view.ui.PreparacaoActivity
import com.mobile.rabbit.view.ui.components.setRodadas
import com.mobile.rabbit.view.ui.compartilharPdf
import com.mobile.rabbit.view.ui.configurarCabecalho
import com.mobile.rabbit.view.ui.gravarPdf
import com.mobile.rabbit.view.ui.navegar
import com.mobile.rabbit.view.viewmodel.JogoViewModel
import com.mobile.rabbit.view.viewmodel.MotivoFim

/**
 * Tela de resultado da partida: mostra quem venceu, o motivo, o placar e o gráfico de acertos,
 * e permite exportar ou compartilhar o resumo em PDF.
 */
class ResultadoFragment : Fragment() {

    private val viewModel: JogoViewModel by activityViewModels()

    /** Binding da view do Fragment; só existe entre [onCreateView] e [onDestroyView]. */
    private var _binding: FragmentResultadoBinding? = null
    private val binding get() = _binding!!

    /** Abre o seletor de documentos e grava o PDF do resumo no local escolhido. */
    private val exportarPdfLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        uri?.let {
            gravarPdf(it, viewModel.obterPartidaPdf(), ConteudoPdf.RESUMO_E_GABARITO)
        }
    }

    /**
     * Cria a view do Fragment a partir do binding.
     *
     * @param inflater usado para inflar o layout.
     * @param container view pai, se existir.
     * @param savedInstanceState estado salvo do Fragment, se existir.
     * @return a view raiz do layout.
     */
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentResultadoBinding.inflate(inflater, container, false)
        return binding.root
    }

    /**
     * Liga os botões e observa o resultado da partida.
     *
     * @param view view raiz do Fragment.
     * @param savedInstanceState estado salvo do Fragment, se existir.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setListener()
        setObserver()
    }

    /** Libera o binding quando a view do Fragment é destruída, para não vazar memória. */
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    /**
     * Liga o cabeçalho e os botões de histórico, PDF, início e nova partida.
     */
    private fun setListener() {
        configurarCabecalho(binding.cabecalho, R.string.result_title)

        binding.historyButton.setOnClickListener {
            navegar(R.id.action_resultado_to_historico)
        }

        binding.exportPdfButton.setOnClickListener {
            exportarPdfLauncher.launch(ArquivosPdf.nomePara(ConteudoPdf.RESUMO_E_GABARITO))
        }

        binding.sharePdfButton.setOnClickListener {
            compartilharPdf(viewModel.obterPartidaPdf(), ConteudoPdf.RESUMO_E_GABARITO)
        }

        binding.homeButton.setOnClickListener {
            recomecarCom(PreparacaoActivity.criarIntent(requireContext(), pularSplash = true))
        }

        binding.newGameButton.setOnClickListener {
            val contexto = requireContext()
            recomecarCom(
                PreparacaoActivity.criarIntent(contexto, pularSplash = true),
                PartidaActivity.criarIntent(contexto)
            )
        }
    }

    /**
     * Reinicia a pilha de telas: fecha as Activities atuais e abre as informadas, em ordem
     * (a última fica por cima).
     *
     * Para "Nova partida", o Início fica por baixo da criação de equipes, então o botão
     * voltar leva ao Início em vez de sair do app.
     *
     * @param destinos Intents a abrir; o primeiro vira a raiz da nova pilha.
     */
    private fun recomecarCom(vararg destinos: Intent) {
        destinos.first().addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        ContextCompat.startActivities(requireContext(), arrayOf(*destinos))
    }

    /**
     * Observa o vencedor e as rodadas da partida.
     */
    private fun setObserver() {
        viewModel.vencedor.observe(viewLifecycleOwner) { vencedor ->
            if (vencedor != null) mostrarResultado(vencedor)
        }

        viewModel.rodadas.observe(viewLifecycleOwner) { rodadas ->
            binding.roundsChart.setRodadas(rodadas)
        }
    }

    /**
     * Mostra o vencedor, o motivo do fim e as cartas encontradas por cada equipe.
     *
     * @param vencedor número da equipe vencedora (1 ou 2).
     */
    private fun mostrarResultado(vencedor: Int) {
        val corVencedora = nomeDaCor(vencedor)
        val corPerdedora = nomeDaCor(if (vencedor == 1) 2 else 1)

        binding.headline.text = getString(R.string.result_winner, corVencedora)
        binding.subtitle.text = when (viewModel.motivoFim.value) {
            MotivoFim.ASSASSINO ->
                getString(R.string.result_subtitle_assassin, corPerdedora.lowercase())
            MotivoFim.TODAS_AS_PALAVRAS ->
                getString(R.string.result_subtitle_all_found, corVencedora.lowercase())
            null -> ""
        }
        binding.scoreOrange.text = viewModel.cartasEncontradas(1).toString()
        binding.scoreGreen.text = viewModel.cartasEncontradas(2).toString()
    }

    /**
     * Devolve o nome da cor de uma equipe, como "Laranja" ou "Verde".
     *
     * @param equipe número da equipe (1 ou 2).
     * @return o nome da cor, no idioma do app.
     */
    private fun nomeDaCor(equipe: Int): String =
        getString(if (equipe == 1) R.string.team_orange else R.string.team_green)
}