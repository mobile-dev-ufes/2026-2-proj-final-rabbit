package com.mobile.rabbit.view.ui.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.mobile.rabbit.R
import com.mobile.rabbit.view.ui.configurarCabecalho

/**
 * Tela com as regras do jogo. O botão final leva à criação de equipes.
 */
class ComoJogarFragment : Fragment(R.layout.fragment_como_jogar) {

    /**
     * Configura o cabeçalho com o ícone de menu e o botão "Vamos jogar".
     *
     * @param view view raiz do Fragment.
     * @param savedInstanceState estado salvo do Fragment, se existir.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        configurarCabecalho(view.findViewById(R.id.cabecalho), R.string.how_title, comMenu = true)

        view.findViewById<View>(R.id.start)?.setOnClickListener {
            val opcoes = NavOptions.Builder()
                .setPopUpTo(R.id.inicioFragment, false)
                .build()
            findNavController().navigate(R.id.criarEquipesFragment, null, opcoes)
        }
    }
}
