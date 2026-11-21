package com.mobile.rabbit.view.ui

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.mobile.rabbit.R

/**
 * Tela de abertura do app.
 *
 * Mostra a marca por [TEMPO_SPLASH_MS] milissegundos e segue para o Início.
 */
class SplashFragment : Fragment(R.layout.fragment_splash) {

    /**
     * Agenda a ida para o Início. O agendamento está preso à view: se a tela for destruída
     * antes do prazo, nada é executado.
     *
     * @param view view raiz do Fragment.
     * @param savedInstanceState estado salvo do Fragment, se existir.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.postDelayed({
            if (isAdded) navegar(R.id.action_splash_to_inicio)
        }, TEMPO_SPLASH_MS)
    }

    private companion object {
        const val TEMPO_SPLASH_MS = 2000L
    }
}
