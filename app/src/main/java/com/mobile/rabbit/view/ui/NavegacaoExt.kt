package com.mobile.rabbit.view.ui

import android.graphics.Color
import androidx.activity.OnBackPressedCallback
import androidx.annotation.IdRes
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.mobile.rabbit.databinding.DialogConfirmarSaidaBinding
import androidx.core.graphics.drawable.toDrawable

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

/**
 * Exibe um diálogo personalizado confirmando se o jogador deseja abandonar a partida atual.
 */
fun Fragment.exibirDialogoConfirmacaoSaida() {
    val binding = DialogConfirmarSaidaBinding.inflate(layoutInflater)

    val dialog = MaterialAlertDialogBuilder(requireContext())
        .setView(binding.root)
        .create()

    dialog.window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())

    binding.btnSair.setOnClickListener {
        dialog.dismiss()
        requireActivity().finish()
    }

    binding.btnCancelar.setOnClickListener {
        dialog.dismiss()
    }

    dialog.show()
}

/**
 * Registra o retorno do sistema (botão/gesto voltar) para exibir o diálogo de confirmação de saída da partida.
 */
fun Fragment.confirmarSaidaAoVoltar() {
    val callback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            exibirDialogoConfirmacaoSaida()
        }
    }
    requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)
}
