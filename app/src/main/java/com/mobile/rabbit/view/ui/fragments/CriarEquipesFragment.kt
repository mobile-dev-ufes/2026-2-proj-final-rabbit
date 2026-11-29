package com.mobile.rabbit.view.ui.fragments

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.mobile.rabbit.R
import com.mobile.rabbit.data.model.EquipeModel
import com.mobile.rabbit.data.remote.PalavrasRemoteSource
import com.mobile.rabbit.data.repository.PalavraRepository
import com.mobile.rabbit.databinding.FragmentCriarEquipesBinding
import com.mobile.rabbit.utils.Resource
import com.mobile.rabbit.view.ui.configurarCabecalho
import com.mobile.rabbit.view.ui.navegar
import com.mobile.rabbit.view.ui.voltar
import com.mobile.rabbit.view.viewmodel.JogoViewModel
import java.util.Locale

/**
 * Tela de criação das equipes: valida o formulário, busca as palavras no Firestore,
 * inicializa a partida na [JogoViewModel] e navega para a tela de dicas do mestre.
 */
class CriarEquipesFragment : Fragment() {

    private val viewModel: JogoViewModel by activityViewModels()

    /** Binding da view do Fragment; só existe entre [onCreateView] e [onDestroyView]. */
    private var _binding: FragmentCriarEquipesBinding? = null
    private val binding get() = _binding!!

    private val handler = Handler(Looper.getMainLooper())

    /**
     * Cria a view do Fragment a partir do binding.
     *
     * @param inflater usado para inflar o layout.
     * @param container view pai, se existir.
     * @param savedInstanceState estado salvo do Fragment, se existir.
     * @return a view raiz do layout.
     */
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCriarEquipesBinding.inflate(inflater, container, false)
        return binding.root
    }

    /**
     * Liga a seta de voltar, o seletor de idioma das cartas e o botão de iniciar.
     *
     * @param view view raiz do Fragment.
     * @param savedInstanceState estado salvo do Fragment, se existir.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        configurarCabecalho(binding.cabecalho, R.string.teams_title)

        val isEnglish = Locale.getDefault().language == "en"
        binding.switchLanguage.isChecked = isEnglish
        binding.textLanguageStatus.setText(
            if (isEnglish) R.string.teams_language_en else R.string.teams_language_pt
        )

        binding.switchLanguage.setOnCheckedChangeListener { _, isChecked ->
            binding.textLanguageStatus.setText(
                if (isChecked) R.string.teams_language_en else R.string.teams_language_pt
            )
        }

        binding.startButton.setOnClickListener {
            if (formularioValido()) iniciarPartida()
        }
    }

    /** Cancela a espera da busca e libera o binding quando a view é destruída. */
    override fun onDestroyView() {
        super.onDestroyView()
        handler.removeCallbacksAndMessages(null)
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
        val textoMestreLaranja = mestreLaranja.text.toString().trim()
        val textoMestreVerde = mestreVerde.text.toString().trim()

        if (textoNomeLaranja.isEmpty()) marcarErro(nomeLaranja, R.string.teams_error_name_required)
        if (mestreLaranja.text.isBlank()) marcarErro(mestreLaranja, R.string.teams_error_master_required)
        if (textoNomeVerde.isEmpty()) marcarErro(nomeVerde, R.string.teams_error_name_required)
        if (mestreVerde.text.isBlank()) marcarErro(mestreVerde, R.string.teams_error_master_required)
        if (textoNomeLaranja.isNotEmpty() && textoNomeLaranja.equals(textoNomeVerde, ignoreCase = true)) {
            marcarErro(nomeVerde, R.string.teams_error_names_equal)
        }
        if (textoMestreLaranja.isNotEmpty() && textoMestreLaranja.equals(textoMestreVerde, ignoreCase = true)) {
            marcarErro(mestreVerde, R.string.teams_error_master_equal)
        }
        val textoSenha = senha.text.toString().trim()
        if (textoSenha.isEmpty()) {
            marcarErro(senha, R.string.teams_error_password_required)
        } else if (textoSenha.length < TAMANHO_MINIMO_SENHA) {
            marcarErro(senha, R.string.teams_error_password_short)
        }

        primeiroErro?.requestFocus()
        return primeiroErro == null
    }

    /**
     * Busca as palavras do idioma escolhido e, quando chegam, inicializa a partida e navega para as Dicas.
     *
     * Enquanto busca, o botão fica desligado e mostra "Preparando a toca…"; se falhar ou demorar
     * mais que [TIMEOUT_PALAVRAS_MS], volta ao normal e avisa o motivo. Só a primeira resposta
     * (rede, falha ou tempo esgotado) vale.
     */
    private fun iniciarPartida() {
        val idioma = if (binding.switchLanguage.isChecked) "en" else "pt"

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

        binding.startButton.isEnabled = false
        binding.startButton.setText(R.string.splash_loading)

        var terminou = false
        lateinit var tempoEsgotado: Runnable

        fun concluir(palavras: List<String>?) {
            if (terminou || _binding == null) return
            terminou = true
            handler.removeCallbacks(tempoEsgotado)
            when {
                palavras == null -> falhar(R.string.words_error_load)
                palavras.distinct().size < PALAVRAS_MINIMAS -> falhar(R.string.words_empty)
                else -> {
                    viewModel.iniciarPartida(
                        palavras = palavras,
                        idioma = idioma,
                        equipe1 = equipe1,
                        equipe2 = equipe2,
                        senha = senha
                    )
                    navegar(R.id.action_criar_equipes_to_dicas)
                }
            }
        }

        tempoEsgotado = Runnable { concluir(null) }
        handler.postDelayed(tempoEsgotado, TIMEOUT_PALAVRAS_MS)

        PalavraRepository(requireContext())
            .getPalavras(idioma)
            .observe(viewLifecycleOwner) { resource ->
                when (resource) {
                    is Resource.Success -> concluir(resource.data)
                    is Resource.Empty -> concluir(emptyList())
                    is Resource.Error -> concluir(null)
                    is Resource.Loading -> Unit
                }
            }
    }

    /**
     * Volta o botão ao normal e avisa o usuário do problema.
     *
     * @param mensagem texto a mostrar ao usuário.
     */
    private fun falhar(@StringRes mensagem: Int) {
        binding.startButton.isEnabled = true
        binding.startButton.setText(R.string.teams_start)
        Toast.makeText(requireContext(), mensagem, Toast.LENGTH_LONG).show()
    }

    private companion object {
        const val TAMANHO_MINIMO_SENHA = 4
        const val PALAVRAS_MINIMAS = 25
        const val TIMEOUT_PALAVRAS_MS = 8_000L
    }
}
