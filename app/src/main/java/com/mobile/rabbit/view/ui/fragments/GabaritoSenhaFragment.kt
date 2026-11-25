package com.mobile.rabbit.view.ui.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.mobile.rabbit.R
import com.mobile.rabbit.view.ui.navegar
import com.mobile.rabbit.view.ui.voltar
import com.mobile.rabbit.view.viewModel.JogoViewModel

/**
 * Tela de acesso dos mestres: pede a senha antes de mostrar o gabarito.
 */
class GabaritoSenhaFragment : Fragment(R.layout.fragment_gabarito_senha) {
    private val viewModel: JogoViewModel by activityViewModels()
    /**
     * Liga os botões de voltar e de desbloquear.
     *
     * @param view view raiz do Fragment.
     * @param savedInstanceState estado salvo do Fragment, se existir.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<View>(R.id.img_left_arrow)?.setOnClickListener { voltar() }
        view.findViewById<View>(R.id.btn_back_without_opening)?.setOnClickListener { voltar() }
        view.findViewById<View>(R.id.btn_unlock_key)?.setOnClickListener {
            navegar(R.id.action_gabarito_senha_to_gabarito)
        }
    }
}
