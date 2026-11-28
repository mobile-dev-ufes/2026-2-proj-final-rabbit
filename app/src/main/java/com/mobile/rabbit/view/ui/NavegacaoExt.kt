package com.mobile.rabbit.view.ui

import android.graphics.Color
import androidx.activity.OnBackPressedCallback
import androidx.annotation.IdRes
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.mobile.rabbit.databinding.DialogConfirmarSaidaBinding
import androidx.core.graphics.drawable.toDrawable
import android.app.Dialog
import android.content.res.ColorStateList
import androidx.annotation.StringRes
import com.mobile.rabbit.data.model.CartaModel
import com.mobile.rabbit.databinding.DialogCartaAmpliadaBinding
import com.mobile.rabbit.utils.corDeFundoDaCarta
import com.mobile.rabbit.utils.corDoTextoDaCarta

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

/**
 * Exibe a carta revelada em tamanho grande, na cor do seu papel.
 *
 * Um toque em qualquer lugar, dentro ou fora da carta, ou o botão voltar, fecha o diálogo.
 *
 * @param carta a carta que acabou de ser revelada.
 * @param papel texto do que a carta era para a equipe da vez (acerto, neutra, do adversário
 * ou assassina).
 * @param aoFechar chamado quando o diálogo fecha, seja qual for o jeito.
 * @return o diálogo exibido, para a tela poder fechá-lo se for destruída antes.
 */
fun Fragment.exibirDialogoCartaAmpliada(
    carta: CartaModel,
    @StringRes papel: Int,
    aoFechar: () -> Unit
): Dialog {
    val contexto = requireContext()
    val binding = DialogCartaAmpliadaBinding.inflate(layoutInflater)
    val corDoTexto = contexto.corDoTextoDaCarta(carta.cor)

    binding.textCartaAmpliada.text = carta.palavra
    binding.textCartaAmpliada.setTextColor(corDoTexto)
    binding.textCartaPapel.setText(papel)
    binding.textCartaPapel.setTextColor(corDoTexto)
    binding.cartaAmpliada.backgroundTintList =
        ColorStateList.valueOf(contexto.corDeFundoDaCarta(carta.cor))

    val dialog = MaterialAlertDialogBuilder(contexto)
        .setView(binding.root)
        .create()

    dialog.window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
    dialog.window?.setDimAmount(0.6f)
    dialog.setCanceledOnTouchOutside(true)

    binding.root.setOnClickListener { dialog.dismiss() }
    dialog.setOnDismissListener { aoFechar() }

    dialog.show()
    return dialog
}