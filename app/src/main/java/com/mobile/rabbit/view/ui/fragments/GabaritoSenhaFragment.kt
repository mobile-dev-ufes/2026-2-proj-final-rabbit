package com.mobile.rabbit.view.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.mobile.rabbit.R
import com.mobile.rabbit.databinding.FragmentGabaritoSenhaBinding
import com.mobile.rabbit.view.ui.configurarCabecalho
import com.mobile.rabbit.view.ui.navegar
import com.mobile.rabbit.view.ui.voltar
import com.mobile.rabbit.view.viewmodel.JogoViewModel

/**
 * Tela de acesso dos mestres: pede a senha antes de mostrar o gabarito.
 */
class GabaritoSenhaFragment : Fragment() {
    private val viewModel: JogoViewModel by activityViewModels()

    /** Binding da view do Fragment; só existe entre [onCreateView] e [onDestroyView]. */
    private var _binding: FragmentGabaritoSenhaBinding? = null
    private val binding get() = _binding!!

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
        _binding = FragmentGabaritoSenhaBinding.inflate(inflater, container, false)
        return binding.root
    }

    /**
     * Liga os botões de voltar e de desbloquear.
     *
     * @param view view raiz do Fragment
     * @param savedInstanceState estado salvo do Fragment, se existir
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        configurarCabecalho(binding.cabecalho, R.string.access_title)
        binding.btnBackWithoutOpening.setOnClickListener { voltar() }
        binding.btnUnlockKey.setOnClickListener { tentarDesbloquear() }
    }

    /** Libera o binding quando a view do Fragment é destruída, para não vazar memória. */
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    /**
     * Confere a senha digitada: se estiver certa, abre o gabarito; se não, mostra o erro.
     *
     * O campo é limpo nos dois casos, para a senha não ficar na tela.
     */
    private fun tentarDesbloquear() {
        val campo = binding.editMasterPassword
        val tentativa = campo.text.toString()
        campo.text?.clear()
        if (viewModel.senhaConfere(tentativa)) {
            navegar(R.id.action_gabarito_senha_to_gabarito)
        } else {
            campo.error = getString(R.string.access_error_wrong_password)
            campo.requestFocus()
        }
    }
}