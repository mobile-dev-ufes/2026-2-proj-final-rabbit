package com.mobile.rabbit.view.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.mobile.rabbit.R
import com.mobile.rabbit.databinding.FragmentComoJogarBinding
import com.mobile.rabbit.view.ui.configurarCabecalho

/**
 * Tela com as regras do jogo. O botão final leva à criação de equipes.
 */
class ComoJogarFragment : Fragment() {

    private var _binding: FragmentComoJogarBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentComoJogarBinding.inflate(inflater, container, false)
        return binding.root
    }

    /**
     * Configura o cabeçalho com o ícone de menu e o botão "Vamos jogar".
     *
     * @param view view raiz do Fragment.
     * @param savedInstanceState estado salvo do Fragment, se existir.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        configurarCabecalho(binding.cabecalho, R.string.how_title, comMenu = true)

        binding.start.setOnClickListener {
            if (findNavController().currentDestination?.id == R.id.comoJogarFragment) {
                val opcoes = NavOptions.Builder()
                    .setPopUpTo(R.id.inicioFragment, false)
                    .build()
                findNavController().navigate(R.id.criarEquipesFragment, null, opcoes)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
