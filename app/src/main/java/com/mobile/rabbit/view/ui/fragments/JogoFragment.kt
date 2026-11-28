package com.mobile.rabbit.view.ui.fragments

import android.content.res.ColorStateList
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.TextView
import androidx.core.widget.TextViewCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.mobile.rabbit.R
import com.mobile.rabbit.data.model.CartaModel
import com.mobile.rabbit.data.model.CorCarta
import com.mobile.rabbit.databinding.FragmentJogoBinding
import com.mobile.rabbit.export.ConteudoPdf
import com.mobile.rabbit.utils.corContainerDaEquipe
import com.mobile.rabbit.utils.corDeFundoDaCarta
import com.mobile.rabbit.utils.corDoTextoDaCarta
import com.mobile.rabbit.view.ui.configurarCabecalho
import com.mobile.rabbit.view.ui.compartilharPdf
import com.mobile.rabbit.view.ui.confirmarSaidaAoVoltar
import com.mobile.rabbit.view.ui.exibirDialogoConfirmacaoSaida
import com.mobile.rabbit.view.ui.navegar
import com.mobile.rabbit.view.viewmodel.EstadoPartida
import com.mobile.rabbit.view.viewmodel.JogoViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Tela do tabuleiro, onde a equipe escolhe as palavras da rodada.
 */
class JogoFragment : Fragment(R.layout.fragment_jogo) {
    private val viewModel: JogoViewModel by activityViewModels()

    /** Binding da view do Fragment; só existe entre [onViewCreated] e [onDestroyView]. */
    private var _binding: FragmentJogoBinding? = null
    private val binding get() = _binding!!

    /**
     * Indica que a troca de vez foi pedida pelo botão. Nesse caso a tela volta na hora, sem a pausa
     * que existe para ver a carta revelada quando a vez passa sozinha.
     */
    private var trocaImediata = false

    /** Os 25 campos do tabuleiro, na ordem das posições 0 a 24. */
    private val camposDasCartas: List<TextView>
        get() = with(binding) {
            listOf(
                card0, card1, card2, card3, card4,
                card5, card6, card7, card8, card9,
                card10, card11, card12, card13, card14,
                card15, card16, card17, card18, card19,
                card20, card21, card22, card23, card24
            )
        }

    /**
     * Liga os botões e observa cartas, rodada e estado da partida.
     *
     * @param view view raiz do Fragment
     * @param savedInstanceState estado salvo do Fragment, se existir
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentJogoBinding.bind(view)

        binding.textTeamOrangeLabel.text = viewModel.nomeDaEquipe(1).orEmpty()
        binding.textTeamGreenLabel.text = viewModel.nomeDaEquipe(2).orEmpty()

        confirmarSaidaAoVoltar()
        configurarCabecalho(binding.cabecalho, R.string.board_title) { exibirDialogoConfirmacaoSaida() }
        binding.linearBottomButtonsClueViewKey.setOnClickListener {
            navegar(R.id.action_jogo_to_gabarito_senha)
        }
        binding.linearBottomButtonsShareMap.setOnClickListener {
            val partidaPdf = viewModel.obterPartidaPdf()
            compartilharPdf(partidaPdf, ConteudoPdf.TABULEIRO)
        }

        viewModel.cartas.observe(viewLifecycleOwner) { cartas ->
            mostrarCartas(cartas)
            mostrarPlacar(cartas)
        }

        viewModel.rodada.observe(viewLifecycleOwner) { rodada ->
            val cor = getString(
                if (rodada.equipe == 1) R.string.team_orange_caps else R.string.team_green_caps
            )
            binding.textRoundInfo.text = getString(R.string.clue_round_turn, rodada.numero, cor)
            binding.linearRoundInfo.backgroundTintList = null
            binding.linearRoundInfo.setBackgroundResource(
                if (rodada.equipe == 1) R.drawable.corner_orange_container_color
                else R.drawable.corner_green_container_color
            )
            binding.textBoardMasterClueLabelBottom.text = rodada.dica
            binding.linearMasterClueRight.text =
                getString(R.string.board_progress, rodada.acertos, rodada.palpitesPermitidos)
            binding.imgCarrot.setImageResource(if (rodada.equipe == 1) R.drawable.carrot else R.drawable.leaf)
        }

        viewModel.estado.observe(viewLifecycleOwner) { estado ->
            binding.btnEndTurn.isEnabled = estado == EstadoPartida.JOGANDO
            binding.btnEndTurn.alpha = if (estado == EstadoPartida.JOGANDO) 1f else 0.4f
            when (estado) {
                EstadoPartida.AGUARDANDO_DICA ->
                    if (trocaImediata) navegar(R.id.action_jogo_to_dicas)
                    else aposPausa { navegar(R.id.action_jogo_to_dicas) }
                EstadoPartida.FINALIZADA -> aposPausa { navegar(R.id.action_jogo_to_resultado) }
                EstadoPartida.JOGANDO -> Unit
            }
        }

        binding.btnEndTurn.setOnClickListener {
            trocaImediata = true
            viewModel.encerrarVez()
        }
    }

    /** Libera o binding quando a view do Fragment é destruída, para não vazar memória. */
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    /**
     * Escreve a palavra de cada carta, pinta as reveladas e liga o toque para revelar.
     *
     * Como o tabuleiro é observado, a função roda de novo sempre que a lista de cartas muda.
     *
     * @param cartas as 25 cartas do tabuleiro; a de `posicao` i vai para o campo `card_i`.
     */
    private fun mostrarCartas(cartas: List<CartaModel>) {
        val campos = camposDasCartas
        cartas.forEach { carta ->
            val campo = campos[carta.posicao]
            campo.text = carta.palavra
            TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
                campo, 5, 12, 1, TypedValue.COMPLEX_UNIT_SP
            )
            if (carta.revelada) {
                campo.backgroundTintList =
                    ColorStateList.valueOf(requireContext().corDeFundoDaCarta(carta.cor))
                campo.setTextColor(requireContext().corDoTextoDaCarta(carta.cor))
            }
            campo.setOnClickListener { viewModel.revelarCarta(carta.posicao) }
        }
    }

    /**
     * Atualiza o placar das equipes no formato "reveladas / total".
     *
     * @param cartas as 25 cartas do tabuleiro.
     */
    private fun mostrarPlacar(cartas: List<CartaModel>) {
        val laranja = cartas.filter { it.cor == CorCarta.EQUIPE_1 }
        val verde = cartas.filter { it.cor == CorCarta.EQUIPE_2 }
        binding.textTeamOrangeScore.text =
            getString(R.string.score_format, laranja.count { it.revelada }, laranja.size)
        binding.textTeamGreenScore.text =
            getString(R.string.score_format, verde.count { it.revelada }, verde.size)
    }

    /**
     * Espera um instante, para os jogadores verem a carta revelada, e então executa a ação.
     *
     * A espera é cancelada se a tela for fechada antes.
     *
     * @param acao o que fazer depois da pausa.
     */
    private fun aposPausa(acao: () -> Unit) {
        viewLifecycleOwner.lifecycleScope.launch {
            delay(PAUSA_MS)
            acao()
        }
    }

    private companion object {
        /** Tempo, em milissegundos, para ver a carta revelada antes de mudar de tela. */
        const val PAUSA_MS = 1500L
    }
}