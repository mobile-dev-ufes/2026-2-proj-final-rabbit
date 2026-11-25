package com.mobile.rabbit.view.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.mobile.rabbit.R
import com.mobile.rabbit.view.ui.PreparacaoActivity
import com.mobile.rabbit.view.viewModel.JogoViewModel

class ResultadoFragment : Fragment(R.layout.fragment_resultado) {
    private val viewModel: JogoViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.arrow)?.setOnClickListener {
            if (!findNavController().navigateUp()) {
                activity?.finish()
            }
        }

        view.findViewById<View>(R.id.historyButton)?.setOnClickListener {
            if (findNavController().currentDestination?.id == R.id.resultadoFragment) {
                findNavController().navigate(R.id.action_resultado_to_historico)
            }
        }

        val abrirPreparacao = {
            val ctx = context
            if (ctx != null) {
                val intent = PreparacaoActivity.criarIntent(ctx)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
        }

        view.findViewById<View>(R.id.homeButton)?.setOnClickListener {
            abrirPreparacao()
        }

        view.findViewById<View>(R.id.newGameButton)?.setOnClickListener {
            abrirPreparacao()
        }
    }
}
