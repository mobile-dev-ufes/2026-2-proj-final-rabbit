package com.mobile.rabbit.view.ui.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.mobile.rabbit.R
import com.mobile.rabbit.view.ui.navegar
import com.mobile.rabbit.view.ui.voltar

/**
 * Tela da dica do mestre: de lá, a equipe vai ao tabuleiro ou o mestre abre o gabarito.
 */
class DicasFragment : Fragment(R.layout.fragment_dicas) {

    /**
     * Liga a seta de voltar, o botão do gabarito e o botão de passar para a equipe.
     *
     * @param view view raiz do Fragment.
     * @param savedInstanceState estado salvo do Fragment, se existir.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<View>(R.id.arrow)?.setOnClickListener { voltar() }
        view.findViewById<View>(R.id.passButton)?.setOnClickListener {
            navegar(R.id.action_dicas_to_jogo)
        }
        view.findViewById<View>(R.id.viewKeyButton)?.setOnClickListener {
            navegar(R.id.action_dicas_to_gabarito_senha)
        }
    }
}
