package com.mobile.rabbit.view.ui.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.mobile.rabbit.R
import com.mobile.rabbit.view.ui.voltar
import com.mobile.rabbit.view.viewModel.JogoViewModel

/**
 * Tela do gabarito, vista só pelos mestres.
 */
class GabaritoFragment : Fragment(R.layout.fragment_gabarito) {
    private val viewModel: JogoViewModel by activityViewModels()

    /**
     * Liga a seta de voltar e o botão "Voltar ao jogo".
     *
     * @param view view raiz do Fragment.
     * @param savedInstanceState estado salvo do Fragment, se existir.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<View>(R.id.img_left_arrow)?.setOnClickListener { voltar() }
        view.findViewById<View>(R.id.btn_back_to_game)?.setOnClickListener { voltar() }
    }
}
