package com.mobile.rabbit.view.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.mobile.rabbit.R
import com.mobile.rabbit.databinding.FragmentResultadoBinding
import com.mobile.rabbit.export.ConteudoPdf
import com.mobile.rabbit.view.ui.PreparacaoActivity
import com.mobile.rabbit.view.ui.compartilharPdf
import com.mobile.rabbit.view.ui.gravarPdf
import com.mobile.rabbit.view.viewModel.JogoViewModel

/**
 * Tela de resultado da partida.
 */
class ResultadoFragment : Fragment() {
    private val viewModel: JogoViewModel by activityViewModels()

    private var _binding: FragmentResultadoBinding? = null
    private val binding get() = _binding!!

    private val exportarPdfLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        uri?.let {
            val partidaPdf = viewModel.obterPartidaPdf()
            gravarPdf(it, partidaPdf, ConteudoPdf.RESUMO_E_GABARITO)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentResultadoBinding.inflate(inflater, container, false)
        return binding.root
    }

    /**
     * Configura os botões da tela de resultado.
     *
     * @param view view raiz do Fragment.
     * @param savedInstanceState estado salvo do Fragment, se existir.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setListener()
        setObserver()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    fun setListener() {
        binding.arrow.setOnClickListener {
            if (!findNavController().navigateUp()) {
                activity?.finish()
            }
        }

        binding.historyButton.setOnClickListener {
            if (findNavController().currentDestination?.id == R.id.resultadoFragment) {
                findNavController().navigate(R.id.action_resultado_to_historico)
            }
        }

        binding.exportPdfButton.setOnClickListener {
            exportarPdfLauncher.launch("rabbit-resumo.pdf")
        }

        binding.sharePdfButton.setOnClickListener {
            val partidaPdf = viewModel.obterPartidaPdf()
            compartilharPdf(partidaPdf, ConteudoPdf.RESUMO_E_GABARITO)
        }

        val abrirPreparacao = {
            val ctx = context
            if (ctx != null) {
                val intent = PreparacaoActivity.criarIntent(ctx)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
        }

        binding.homeButton.setOnClickListener {
            abrirPreparacao()
        }

        binding.newGameButton.setOnClickListener {
            abrirPreparacao()
        }
    }

    fun setObserver() {
    }
}
