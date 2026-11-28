package com.mobile.rabbit.utils

import android.content.Context
import androidx.core.content.ContextCompat
import com.mobile.rabbit.R
import com.mobile.rabbit.data.model.CorCarta

/**
 * Cor de fundo de uma carta revelada ou do gabarito.
 *
 * A neutra usa o bege em vez de `card_neutral`, que é quase igual ao branco da carta fechada.
 *
 * @param cor papel da carta no tabuleiro.
 * @return a cor resolvida, pronta para uso.
 */
fun Context.corDeFundoDaCarta(cor: CorCarta): Int = ContextCompat.getColor(
    this,
    when (cor) {
        CorCarta.EQUIPE_1 -> R.color.card_team_orange
        CorCarta.EQUIPE_2 -> R.color.card_team_green
        CorCarta.NEUTRA -> R.color.surface_variant
        CorCarta.ASSASSINO -> R.color.card_assassin
    }
)

/**
 * Cor do texto de uma carta, escolhida para ter contraste com o fundo nos dois temas.
 *
 * Cada papel tem seu próprio par fundo/texto. Usar `on_primary` aqui deixava o texto escuro
 * sobre o verde e o preto das cartas no tema escuro, porque `on_primary` inverte no escuro.
 *
 * @param cor papel da carta no tabuleiro.
 * @return a cor resolvida, pronta para uso.
 */
fun Context.corDoTextoDaCarta(cor: CorCarta): Int = ContextCompat.getColor(
    this,
    when (cor) {
        CorCarta.EQUIPE_1 -> R.color.on_orange
        CorCarta.EQUIPE_2 -> R.color.on_card_green
        CorCarta.NEUTRA -> R.color.on_background
        CorCarta.ASSASSINO -> R.color.on_card_assassin
    }
)