package com.mobile.rabbit.view.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.mobile.rabbit.R
import com.mobile.rabbit.data.model.EquipeModel
import com.mobile.rabbit.databinding.FragmentCriarEquipesBinding
import com.mobile.rabbit.view.ui.navegar
import com.mobile.rabbit.view.ui.voltar
import com.mobile.rabbit.view.viewmodel.JogoViewModel

/**
 * Tela de criação das equipes: valida o formulário, inicializa a partida na [JogoViewModel]
 * e navega para a tela de dicas do mestre.
 */
class CriarEquipesFragment : Fragment() {

    private val viewModel: JogoViewModel by activityViewModels()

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
        if (senha.text.isBlank()) {
            marcarErro(senha, R.string.teams_error_password_required)
        } else if (senha.text.length < TAMANHO_MINIMO_SENHA) {
            marcarErro(senha, R.string.teams_error_password_short)
        }

        primeiroErro?.requestFocus()
        return primeiroErro == null
    }

    /**
     * Inicializa os dados da partida na [JogoViewModel] e navega para a tela de Dicas.
     */
    private fun iniciarPartida() {
        val equipe1 = EquipeModel(
            partidaId = 0L,
            numero = 1,
            nome = binding.orangeNameInput.text.toString().trim(),
            mestre = binding.orangeMasterInput.text.toString().trim()
        )
        val equipe2 = EquipeModel(
            partidaId = 0L,
            numero = 2,
            nome = binding.greenNameInput.text.toString().trim(),
            mestre = binding.greenMasterInput.text.toString().trim()
        )
        val senha = binding.passwordInput.text.toString()

        viewModel.iniciarPartida(
            equipe1 = equipe1,
            equipe2 = equipe2,
            senha = senha
        )
        navegar(R.id.action_criar_equipes_to_dicas)
    }

    private companion object {
        const val TAMANHO_MINIMO_SENHA = 4
    }
}
