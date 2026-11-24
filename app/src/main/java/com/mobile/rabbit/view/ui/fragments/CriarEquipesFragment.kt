package com.mobile.rabbit.view.ui.fragments

import android.os.Bundle
import android.view.View
import android.widget.EditText
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import com.mobile.rabbit.R
import com.mobile.rabbit.view.ui.PartidaActivity
import com.mobile.rabbit.view.ui.voltar

/**
 * Tela de criação das equipes: valida o formulário e abre a [com.mobile.rabbit.view.ui.PartidaActivity].
 */
class CriarEquipesFragment : Fragment(R.layout.fragment_criar_equipes) {

    /**
     * Liga a seta de voltar e o botão de iniciar.
     *
     * @param view view raiz do Fragment.
     * @param savedInstanceState estado salvo do Fragment, se existir.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<View>(R.id.arrow)?.setOnClickListener { voltar() }
        view.findViewById<View>(R.id.startButton)?.setOnClickListener {
            if (formularioValido(view)) iniciarPartida()
        }
    }

    /**
     * Valida os campos e mostra a mensagem de erro em cada campo inválido.
     *
     * Regras: nomes das equipes e dos mestres obrigatórios, nomes de equipe diferentes
     * entre si e senha com pelo menos [TAMANHO_MINIMO_SENHA] caracteres.
     *
     * @param view view raiz do Fragment, onde os campos são procurados.
     * @return `true` se todos os campos estão válidos.
     */
    private fun formularioValido(view: View): Boolean {
        val nomeLaranja = view.findViewById<EditText>(R.id.orangeNameInput)
        val mestreLaranja = view.findViewById<EditText>(R.id.orangeMasterInput)
        val nomeVerde = view.findViewById<EditText>(R.id.greenNameInput)
        val mestreVerde = view.findViewById<EditText>(R.id.greenMasterInput)
        val senha = view.findViewById<EditText>(R.id.passwordInput)
        val campos = listOf(nomeLaranja, mestreLaranja, nomeVerde, mestreVerde, senha)
        campos.forEach { it.error = null }

        var primeiroErro: EditText? = null
        fun marcarErro(campo: EditText, @StringRes mensagem: Int) {
            campo.error = getString(mensagem)
            if (primeiroErro == null) primeiroErro = campo
        }

        val textoNomeLaranja = nomeLaranja.text.toString().trim()
        val textoNomeVerde = nomeVerde.text.toString().trim()

        if (textoNomeLaranja.isEmpty()) marcarErro(nomeLaranja, R.string.teams_error_name_required)
        if (mestreLaranja.text.isBlank()) marcarErro(mestreLaranja, R.string.teams_error_master_required)
        if (textoNomeVerde.isEmpty()) marcarErro(nomeVerde, R.string.teams_error_name_required)
        if (mestreVerde.text.isBlank()) marcarErro(mestreVerde, R.string.teams_error_master_required)
        if (textoNomeLaranja.isNotEmpty() && textoNomeLaranja.equals(textoNomeVerde, ignoreCase = true)) {
            marcarErro(nomeVerde, R.string.teams_error_names_equal)
        }
        if (senha.text.length < TAMANHO_MINIMO_SENHA) {
            marcarErro(senha, R.string.teams_error_password_short)
        }

        primeiroErro?.requestFocus()
        return primeiroErro == null
    }

    /**
     * Abre a [com.mobile.rabbit.view.ui.PartidaActivity] e encerra o fluxo de preparação.
     *
     * O id é provisório até o Repository salvar a partida e devolver o id real.
     */
    private fun iniciarPartida() {
        startActivity(PartidaActivity.criarIntent(requireContext(), ID_PARTIDA_PROVISORIO))
        requireActivity().finish()
    }

    private companion object {
        const val TAMANHO_MINIMO_SENHA = 4
        const val ID_PARTIDA_PROVISORIO = 1L
    }
}
