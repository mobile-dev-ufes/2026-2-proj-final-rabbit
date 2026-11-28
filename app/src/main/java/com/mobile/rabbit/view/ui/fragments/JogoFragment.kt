package com.mobile.rabbit.view.ui.fragments

import android.content.res.ColorStateList
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.TextView
import androidx.core.widget.TextViewCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.mobile.rabbit.R
import com.mobile.rabbit.data.model.CartaModel
import com.mobile.rabbit.data.model.CorCarta
import com.mobile.rabbit.databinding.FragmentJogoBinding
import com.mobile.rabbit.export.ConteudoPdf
import android.app.Dialog
import com.mobile.rabbit.utils.corDeFundoDaCarta
import com.mobile.rabbit.utils.corDoTextoDaCarta
import com.mobile.rabbit.view.ui.configurarCabecalho
import com.mobile.rabbit.view.ui.compartilharPdf
import com.mobile.rabbit.view.ui.confirmarSaidaAoVoltar
import com.mobile.rabbit.view.ui.exibirDialogoConfirmacaoSaida
import com.mobile.rabbit.view.ui.navegar
import com.mobile.rabbit.view.viewmodel.EstadoPartida
import com.mobile.rabbit.view.viewmodel.JogoViewModel
import com.mobile.rabbit.view.ui.exibirDialogoCartaAmpliada

/**
 * Tela do tabuleiro, onde a equipe escolhe as palavras da rodada.
 */
class JogoFragment : Fragment(R.layout.fragment_jogo) {
    private val viewModel: JogoViewModel by activityViewModels()

    /** Binding da view do Fragment; só existe entre [onViewCreated] e [onDestroyView]. */
    private var _binding: FragmentJogoBinding? = null
    private val binding get() = _binding!!

    /**
     * Posições das cartas reveladas na última atualização do tabuleiro. Fica `null` até a primeira,
     * para a ampliação não aparecer ao reabrir a tela ou girar o aparelho.
     */
    private var reveladasAnteriores: Set<Int>? = null

    /** O que fazer quando o usuário fechar a carta ampliada, como ir para a próxima tela. */
    private var acaoAoFechar: (() -> Unit)? = null

    /** Diálogo com a carta ampliada; é `null` quando nenhuma carta está sendo mostrada. */
    private var dialogCarta: Dialog? = null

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
            detectarNovaCarta(cartas)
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
                    aposCartaAmpliada { navegar(R.id.action_jogo_to_dicas) }
                EstadoPartida.FINALIZADA ->
                    aposCartaAmpliada { navegar(R.id.action_jogo_to_resultado) }
                EstadoPartida.JOGANDO -> Unit
            }
        }

        binding.btnEndTurn.setOnClickListener { viewModel.encerrarVez() }
    }

    /** Fecha a carta ampliada, se houver, e libera o binding quando a view é destruída. */
    override fun onDestroyView() {
        super.onDestroyView()
        dialogCarta?.setOnDismissListener(null)
        dialogCarta?.dismiss()
        dialogCarta = null
        acaoAoFechar = null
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
     * Descobre se uma carta foi revelada desde a última atualização e, se sim, a mostra ampliada.
     *
     * Na primeira atualização da tela só guarda o estado atual, sem ampliar nada.
     *
     * @param cartas as 25 cartas do tabuleiro.
     */
    private fun detectarNovaCarta(cartas: List<CartaModel>) {
        val reveladas = cartas.filter { it.revelada }.map { it.posicao }.toSet()
        val anteriores = reveladasAnteriores
        reveladasAnteriores = reveladas
        if (anteriores == null) return
        cartas.firstOrNull { it.posicao in reveladas - anteriores }?.let { mostrarCartaAmpliada(it) }
    }

    /**
     * Mostra a carta em tamanho grande, com o que ela era para a equipe da vez.
     *
     * @param carta a carta que acabou de ser revelada.
     */
    private fun mostrarCartaAmpliada(carta: CartaModel) {
        val corDaVez =
            if (viewModel.rodada.value?.equipe == 1) CorCarta.EQUIPE_1 else CorCarta.EQUIPE_2
        val papel = when (carta.cor) {
            CorCarta.ASSASSINO -> R.string.card_role_assassin
            CorCarta.NEUTRA -> R.string.card_role_neutral
            corDaVez -> R.string.card_role_correct
            else -> R.string.card_role_opponent
        }
        dialogCarta = exibirDialogoCartaAmpliada(carta, papel) { aoFecharCartaAmpliada() }
    }

    /** Chamada quando o diálogo fecha: executa a ação que estava esperando por isso, se houver. */
    private fun aoFecharCartaAmpliada() {
        dialogCarta = null
        val acao = acaoAoFechar
        acaoAoFechar = null
        acao?.invoke()
    }

    /**
     * Executa a ação depois que o usuário fechar a carta ampliada. Se nenhuma carta está ampliada,
     * como quando a vez é encerrada pelo botão, executa na hora.
     *
     * @param acao o que fazer, normalmente trocar de tela.
     */
    private fun aposCartaAmpliada(acao: () -> Unit) {
        if (dialogCarta != null) acaoAoFechar = acao else acao()
    }
}