package com.mobile.rabbit.view.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.mobile.rabbit.R
import com.mobile.rabbit.databinding.FragmentInicioBinding
import com.mobile.rabbit.view.ui.configurarCabecalho
import com.mobile.rabbit.view.ui.navegar

/**
 * Tela inicial: leva à criação de equipes e ao histórico, e abre o *drawer* pelo cabeçalho.
 */
class InicioFragment : Fragment() {

    private var _binding: FragmentInicioBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInicioBinding.inflate(inflater, container, false)
        return binding.root
    }

    /**
     * Configura o cabeçalho com o ícone de menu e os botões de navegação.
     *
     * @param view view raiz do Fragment.
     * @param savedInstanceState estado salvo do Fragment, se existir.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        configurarCabecalho(binding.cabecalho, comMenu = true)

        binding.btnCreateTeams.setOnClickListener {
            navegar(R.id.action_inicio_to_criar_equipes)
        }
        binding.btnHistory.setOnClickListener {
            navegar(R.id.action_inicio_to_historico)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
