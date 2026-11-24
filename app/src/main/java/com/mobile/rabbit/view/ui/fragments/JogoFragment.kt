package com.mobile.rabbit.view.ui.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.mobile.rabbit.R
import com.mobile.rabbit.view.ui.navegar
import com.mobile.rabbit.view.ui.voltar

/**
 * Tela do tabuleiro, onde a equipe escolhe as palavras da rodada.
 */
class JogoFragment : Fragment(R.layout.fragment_jogo) {

    /**
     * Liga a seta de voltar e o botão que abre o gabarito.
     *
     * @param view view raiz do Fragment.
     * @param savedInstanceState estado salvo do Fragment, se existir.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<View>(R.id.img_left_arrow)?.setOnClickListener { voltar() }
        view.findViewById<View>(R.id.linear_bottom_buttons_clue_view_key)?.setOnClickListener {
            navegar(R.id.action_jogo_to_gabarito_senha)
        }
    }
}
