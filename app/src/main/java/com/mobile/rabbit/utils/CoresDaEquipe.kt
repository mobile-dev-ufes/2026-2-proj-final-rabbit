package com.mobile.rabbit.utils

import android.content.Context
import androidx.core.content.ContextCompat
import com.mobile.rabbit.R

/**
 * Cor principal de uma equipe, usada em botões e destaques.
 *
 * @param equipe número da equipe (1 laranja, 2 verde)
 * @return a cor resolvida, pronta para uso
 */
fun Context.corPrincipalDaEquipe(equipe: Int): Int =
    ContextCompat.getColor(this, if (equipe == 1) R.color.rabbit_orange else R.color.rabbit_green)

/**
 * Cor clara de fundo de uma equipe, usada em faixas e cartões.
 *
 * @param equipe número da equipe (1 laranja, 2 verde)
 * @return a cor resolvida, pronta para uso
 */
fun Context.corContainerDaEquipe(equipe: Int): Int =
    ContextCompat.getColor(
        this,
        if (equipe == 1) R.color.rabbit_orange_container else R.color.rabbit_green_container
    )