package com.mobile.rabbit.view.ui.fragments

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.mobile.rabbit.R
import com.mobile.rabbit.databinding.FragmentDicasBinding
import com.mobile.rabbit.utils.corContainerDaEquipe
import com.mobile.rabbit.utils.corDoTextoSobreEquipe
import com.mobile.rabbit.utils.corPrincipalDaEquipe
import com.mobile.rabbit.view.ui.configurarCabecalho
import com.mobile.rabbit.view.ui.confirmarSaidaAoVoltar
import com.mobile.rabbit.view.ui.exibirDialogoConfirmacaoSaida
import com.mobile.rabbit.view.ui.navegar
import com.mobile.rabbit.view.viewmodel.JogoViewModel

/**
 * Tela da dica do mestre: ele escreve a palavra, escolhe quantos palpites a equipe terá
 * e passa o aparelho para a equipe. Também pode abrir o gabarito.
 */
class DicasFragment : Fragment() {

    private val viewModel: JogoViewModel by activityViewModels()

    /** Binding da view do Fragment; só existe entre [onCreateView] e [onDestroyView]. */
    private var _binding: FragmentDicasBinding? = null
    private val binding get() = _binding!!

    /** Os botões de número, de 1 a 9, na ordem. */
    private val numeros: List<TextView>
        get() = with(binding) { listOf(num1, num2, num3, num4, num5, num6, num7, num8, num9) }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDicasBinding.inflate(inflater, container, false)
        return binding.root
    }

    /**
     * Liga os botões, o campo da dica, a escolha de palpites e o cabeçalho da vez.
     *
     * @param view view raiz do Fragment.
     * @param savedInstanceState estado salvo do Fragment, se existir.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        confirmarSaidaAoVoltar()
        configurarCabecalho(binding.cabecalho, R.string.clue_title) { exibirDialogoConfirmacaoSaida() }
        binding.viewKeyButton.setOnClickListener {
            navegar(R.id.action_dicas_to_gabarito_senha)
        }
        binding.passButton.setOnClickListener { passarParaEquipe() }

        viewModel.equipeDaVez.observe(viewLifecycleOwner) { equipe ->
            mostrarCabecalho(equipe)
        }

        numeros.forEachIndexed { indice, numero ->
            numero.setOnClickListener {
                viewModel.palpitesEscolhidos = indice + 1
                mostrarNumeros()
                mostrarPrevia()
            }
        }
        binding.clueInput.doAfterTextChanged { mostrarPrevia() }

        mostrarNumeros()
        mostrarPrevia()
    }

    /** Libera o binding quando a view do Fragment é destruída, para não vazar memória. */
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }


    /**
     * Registra a dica e vai para o tabuleiro; se o campo estiver vazio, mostra o erro.
     *
     * O campo é limpo antes de sair, para a dica da próxima equipe começar em branco.
     */
    private fun passarParaEquipe() {
        val dica = binding.clueInput.text.toString().trim()
        if (dica.isEmpty()) {
            binding.clueInput.error = getString(R.string.clue_error_required)
            binding.clueInput.requestFocus()
        } else {
            viewModel.registrarDica(dica)
            binding.clueInput.text?.clear()
            navegar(R.id.action_dicas_to_jogo)
        }
    }

    /**
     * Mostra o número da rodada, a equipe da vez e o nome do mestre, com as cores da equipe.
     *
     * @param equipe número da equipe (1 ou 2) que joga agora.
     */
    private fun mostrarCabecalho(equipe: Int) {
        val cor = getString(if (equipe == 1) R.string.team_orange_caps else R.string.team_green_caps)
        val mestre = viewModel.mestreDaEquipe(equipe).orEmpty()
        binding.roundText.text = getString(R.string.clue_round_turn, viewModel.numeroDaRodada, cor)
        binding.headline.text = getString(R.string.clue_your_turn, mestre)
        binding.roundBanner.backgroundTintList =
            ColorStateList.valueOf(requireContext().corContainerDaEquipe(equipe))
        binding.passButton.backgroundTintList =
            ColorStateList.valueOf(requireContext().corPrincipalDaEquipe(equipe))
        binding.passButton.setTextColor(requireContext().corDoTextoSobreEquipe(equipe))
        binding.teamIcon.setImageResource(if (equipe == 1) R.drawable.carrot else R.drawable.leaf)
        mostrarNumeros()
    }

    /**
     * Destaca o número de palpites escolhido, na cor da equipe da vez, e desabilita os
     * números maiores que o total de cartas que a equipe ainda tem a acertar.
     */
    private fun mostrarNumeros() {
        val equipe = viewModel.equipeDaVez.value ?: 1
        val corSelecionada = ColorStateList.valueOf(requireContext().corPrincipalDaEquipe(equipe))
        val maximo = viewModel.maximoDePalpites
        numeros.forEachIndexed { indice, numero ->
            val selecionado = indice + 1 == viewModel.palpitesEscolhidos
            val habilitado = indice + 1 <= maximo
            numero.isEnabled = habilitado
            numero.alpha = if (habilitado) 1f else 0.35f
            numero.setBackgroundResource(
                if (selecionado) R.drawable.bg_number_selected_orange else R.drawable.bg_number
            )
            numero.backgroundTintList = if (selecionado) corSelecionada else null
            numero.setTextColor(
                if (selecionado) requireContext().corDoTextoSobreEquipe(equipe)
                else ContextCompat.getColor(requireContext(), R.color.on_background)
            )
        }
    }

    /**
     * Atualiza a prévia da dica, no formato "PALAVRA · palpites".
     *
     * Se o campo estiver vazio, a prévia mostra um traço no lugar da palavra.
     */
    private fun mostrarPrevia() {
        val palavra = binding.clueInput.text.toString().trim().uppercase().ifEmpty { "—" }
        binding.previewText.text =
            getString(R.string.clue_format, palavra, viewModel.palpitesEscolhidos)
    }
}
