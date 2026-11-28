package com.mobile.rabbit.view.ui.fragments

import android.content.res.ColorStateList
import android.os.Bundle
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.widget.TextViewCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.mobile.rabbit.R
import com.mobile.rabbit.data.model.CartaModel
import com.mobile.rabbit.data.model.CorCarta
import com.mobile.rabbit.databinding.FragmentGabaritoBinding
import com.mobile.rabbit.export.ConteudoPdf
import com.mobile.rabbit.utils.corDeFundoDaCarta
import com.mobile.rabbit.utils.corDoTextoDaCarta
import com.mobile.rabbit.view.ui.configurarCabecalho
import com.mobile.rabbit.view.ui.compartilharPdf
import com.mobile.rabbit.view.ui.voltar
import com.mobile.rabbit.view.viewmodel.JogoViewModel

/**
 * Tela do gabarito, vista só pelos mestres: mostra o papel de cada carta do tabuleiro.
 */
class GabaritoFragment : Fragment() {
    private val viewModel: JogoViewModel by activityViewModels()

    /** Binding da view do Fragment; só existe entre [onCreateView] e [onDestroyView]. */
    private var _binding: FragmentGabaritoBinding? = null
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
        _binding = FragmentGabaritoBinding.inflate(inflater, container, false)
        return binding.root
    }

    /**
     * Liga a seta de voltar, o botão "Voltar ao jogo" e a exibição do gabarito.
     *
     * @param view view raiz do Fragment.
     * @param savedInstanceState estado salvo do Fragment, se existir.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        configurarCabecalho(binding.cabecalho, R.string.key_title)
        binding.btnBackToGame.setOnClickListener { voltar() }
        binding.btnShareKeyMap.setOnClickListener {
            val partidaPdf = viewModel.obterPartidaPdf()
            compartilharPdf(partidaPdf, ConteudoPdf.GABARITO)
        }

        viewModel.cartas.observe(viewLifecycleOwner) { cartas ->
            mostrarCartas(cartas)
            mostrarResumo(cartas)
        }
    }

    /** Libera o binding quando a view do Fragment é destruída, para não vazar memória. */
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    /**
     * Mostra a palavra de cada carta na cor do seu papel.
     *
     * As cartas que já foram reveladas ficam esmaecidas, para o mestre ver o que ainda resta.
     *
     * @param cartas as 25 cartas do tabuleiro; a de `posicao` i vai para o campo `card_i`.
     */
    private fun mostrarCartas(cartas: List<CartaModel>) {
        val campos = camposDasCartas
        val contexto = requireContext()
        cartas.forEach { carta ->
            val campo = campos[carta.posicao]
            campo.text = carta.palavra
            TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
                campo, 5, 12, 1, TypedValue.COMPLEX_UNIT_SP
            )
            campo.backgroundTintList = ColorStateList.valueOf(contexto.corDeFundoDaCarta(carta.cor))
            campo.setTextColor(contexto.corDoTextoDaCarta(carta.cor))
            campo.alpha = if (carta.revelada) 0.45f else 1f
        }
    }

    /**
     * Escreve o resumo com o total de cartas de cada papel.
     *
     * @param cartas as 25 cartas do tabuleiro.
     */
    private fun mostrarResumo(cartas: List<CartaModel>) {
        binding.textKeySummary.text = getString(
            R.string.key_summary,
            cartas.count { it.cor == CorCarta.EQUIPE_1 },
            cartas.count { it.cor == CorCarta.EQUIPE_2 },
            cartas.count { it.cor == CorCarta.NEUTRA },
            cartas.count { it.cor == CorCarta.ASSASSINO }
        )
    }
}