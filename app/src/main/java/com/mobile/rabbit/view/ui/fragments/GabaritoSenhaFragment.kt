package com.mobile.rabbit.view.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.mobile.rabbit.R
import com.mobile.rabbit.databinding.FragmentGabaritoSenhaBinding
import com.mobile.rabbit.view.ui.navegar
import com.mobile.rabbit.view.ui.voltar
import com.mobile.rabbit.view.viewModel.JogoViewModel

/**
 * Tela de acesso dos mestres: pede a senha antes de mostrar o gabarito.
 */
class GabaritoSenhaFragment : Fragment() {
    private val viewModel: JogoViewModel by activityViewModels()

    private var _binding: FragmentGabaritoSenhaBinding? = null
    private val binding get() = _binding!!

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
     * @param view view raiz do Fragment.
     * @param savedInstanceState estado salvo do Fragment, se existir.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.imgLeftArrow.setOnClickListener { voltar() }
        binding.btnBackWithoutOpening.setOnClickListener { voltar() }
        binding.btnUnlockKey.setOnClickListener {
            navegar(R.id.action_gabarito_senha_to_gabarito)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
