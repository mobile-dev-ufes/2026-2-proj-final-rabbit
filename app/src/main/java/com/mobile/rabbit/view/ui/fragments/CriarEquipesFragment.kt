package com.mobile.rabbit.view.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import com.mobile.rabbit.R
import com.mobile.rabbit.databinding.FragmentCriarEquipesBinding
import com.mobile.rabbit.view.ui.PartidaActivity
import com.mobile.rabbit.view.ui.voltar

/**
 * Tela de criação das equipes: valida o formulário e abre a [PartidaActivity].
 */
class CriarEquipesFragment : Fragment() {

    private var _binding: FragmentCriarEquipesBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCriarEquipesBinding.inflate(inflater, container, false)
        return binding.root
    }

    /**
     * Liga a seta de voltar e o botão de iniciar.
     *
     * @param view view raiz do Fragment.
     * @param savedInstanceState estado salvo do Fragment, se existir.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.arrow.setOnClickListener { voltar() }
        binding.startButton.setOnClickListener {
            if (formularioValido()) iniciarPartida()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    /**
     * Valida os campos e mostra a mensagem de erro em cada campo inválido.
     *
     * Regras: nomes das equipes e dos mestres obrigatórios, nomes de equipe diferentes
     * entre si e senha com pelo menos [TAMANHO_MINIMO_SENHA] caracteres.
     *
     * @return `true` se todos os campos estão válidos.
     */
    private fun formularioValido(): Boolean {
        val nomeLaranja = binding.orangeNameInput
        val mestreLaranja = binding.orangeMasterInput
        val nomeVerde = binding.greenNameInput
        val mestreVerde = binding.greenMasterInput
        val senha = binding.passwordInput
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
     * Abre a [PartidaActivity] e encerra o fluxo de preparação.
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
