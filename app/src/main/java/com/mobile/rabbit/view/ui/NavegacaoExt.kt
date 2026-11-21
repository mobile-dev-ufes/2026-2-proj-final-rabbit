package com.mobile.rabbit.view.ui

import androidx.annotation.IdRes
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

/**
 * Executa uma ação de navegação do grafo apenas se ela existir a partir do destino atual.
 *
 * Evita o crash por toque duplo: o segundo toque chega quando o destino já mudou e o
 * `navigate` lançaria `IllegalArgumentException`.
 *
 * @param acao id da ação (`action_*`) declarada no grafo de navegação.
 */
fun Fragment.navegar(@IdRes acao: Int) {
    val controlador = findNavController()
    if (controlador.currentDestination?.getAction(acao) != null) {
        controlador.navigate(acao)
    }
}

/**
 * Volta uma tela no grafo de navegação; se não houver para onde voltar, fecha a Activity.
 */
fun Fragment.voltar() {
    if (!findNavController().navigateUp()) {
        requireActivity().finish()
    }
}
