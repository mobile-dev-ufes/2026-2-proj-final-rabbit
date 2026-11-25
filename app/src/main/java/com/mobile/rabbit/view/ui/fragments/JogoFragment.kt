package com.mobile.rabbit.view.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.mobile.rabbit.R
import com.mobile.rabbit.data.model.CartaModel
import com.mobile.rabbit.databinding.FragmentJogoBinding
import com.mobile.rabbit.view.ui.navegar
import com.mobile.rabbit.view.ui.voltar
import com.mobile.rabbit.view.viewModel.JogoViewModel

/**
 * Tela do tabuleiro, onde a equipe escolhe as palavras da rodada.
 */
class JogoFragment : Fragment() {
    private val viewModel: JogoViewModel by activityViewModels()

    /** Binding da view do Fragment; só existe entre [onCreateView] e [onDestroyView]. */
    private var _binding: FragmentJogoBinding? = null
    private val binding get() = _binding!!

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

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentJogoBinding.inflate(inflater, container, false)
        return binding.root
    }

    /**
     * Liga a seta de voltar, o botão que abre o gabarito, as cartas e a dica da rodada.
     *
     * @param view view raiz do Fragment.
     * @param savedInstanceState estado salvo do Fragment, se existir.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.imgLeftArrow.setOnClickListener { voltar() }
        binding.linearBottomButtonsClueViewKey.setOnClickListener {
            navegar(R.id.action_jogo_to_gabarito_senha)
        }

        viewModel.cartas.observe(viewLifecycleOwner) { cartas ->
            mostrarCartas(cartas)
        }

        viewModel.rodada.observe(viewLifecycleOwner) { rodada ->
            binding.textBoardMasterClueLabelBottom.text = rodada.dica
            binding.linearMasterClueRight.text =
                getString(R.string.board_progress, rodada.acertos, rodada.palpitesPermitidos)
        }
    }

    /** Libera o binding quando a view do Fragment é destruída, para não vazar memória. */
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    /**
     * Escreve a palavra de cada carta no campo correspondente do tabuleiro.
     *
     * Como o tabuleiro é observado, a função roda de novo sempre que a lista de cartas muda.
     *
     * @param cartas as 25 cartas do tabuleiro; a de `posicao` i vai para o campo `card_i`.
     */
    private fun mostrarCartas(cartas: List<CartaModel>) {
        val campos = camposDasCartas
        cartas.forEach { carta -> campos[carta.posicao].text = carta.palavra }
    }
}
