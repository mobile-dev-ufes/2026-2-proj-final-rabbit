package com.mobile.rabbit.view.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.mobile.rabbit.databinding.FragmentGabaritoBinding
import com.mobile.rabbit.view.ui.voltar
import com.mobile.rabbit.view.viewModel.JogoViewModel

/**
 * Tela do gabarito, vista só pelos mestres.
 */
class GabaritoFragment : Fragment() {
    private val viewModel: JogoViewModel by activityViewModels()

    private var _binding: FragmentGabaritoBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGabaritoBinding.inflate(inflater, container, false)
        return binding.root
    }

    /**
     * Liga a seta de voltar e o botão "Voltar ao jogo".
     *
     * @param view view raiz do Fragment.
     * @param savedInstanceState estado salvo do Fragment, se existir.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.imgLeftArrow.setOnClickListener { voltar() }
        binding.btnBackToGame.setOnClickListener { voltar() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
