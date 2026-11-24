package com.mobile.rabbit.view.ui.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.mobile.rabbit.R
import com.mobile.rabbit.view.ui.voltar

/**
 * Tela do histórico de partidas, usada nos dois fluxos (preparação e partida).
 */
class HistoricoFragment : Fragment(R.layout.fragment_historico) {

    /**
     * Liga a seta de voltar.
     *
     * @param view view raiz do Fragment.
     * @param savedInstanceState estado salvo do Fragment, se existir.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<View>(R.id.arrow)?.setOnClickListener { voltar() }
    }
}
