package com.mobile.rabbit.view.ui.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.mobile.rabbit.R
import com.mobile.rabbit.view.ui.configurarCabecalho
import com.mobile.rabbit.view.ui.navegar

/**
 * Tela inicial: leva à criação de equipes e ao histórico, e abre o *drawer* pelo cabeçalho.
 */
class InicioFragment : Fragment(R.layout.fragment_inicio) {

    /**
     * Configura o cabeçalho com o ícone de menu e os botões de navegação.
     *
     * @param view view raiz do Fragment.
     * @param savedInstanceState estado salvo do Fragment, se existir.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        configurarCabecalho(view.findViewById(R.id.cabecalho), comMenu = true)

        view.findViewById<View>(R.id.btn_create_teams)?.setOnClickListener {
            navegar(R.id.action_inicio_to_criar_equipes)
        }
        view.findViewById<View>(R.id.btn_history)?.setOnClickListener {
            navegar(R.id.action_inicio_to_historico)
        }
    }
}
