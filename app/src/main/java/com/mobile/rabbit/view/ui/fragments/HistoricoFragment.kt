package com.mobile.rabbit.view.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.mobile.rabbit.databinding.FragmentHistoricoBinding
import com.mobile.rabbit.view.ui.voltar

/**
 * Tela do histórico de partidas, usada nos dois fluxos (preparação e partida).
 */
class HistoricoFragment : Fragment() {

    private var _binding: FragmentHistoricoBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoricoBinding.inflate(inflater, container, false)
        return binding.root
    }

    /**
     * Liga a seta de voltar.
     *
     * @param view view raiz do Fragment.
     * @param savedInstanceState estado salvo do Fragment, se existir.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.arrow.setOnClickListener { voltar() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
