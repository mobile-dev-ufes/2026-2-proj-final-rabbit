package com.mobile.rabbit.data.model

/**
 * Define o papel e a afiliação de uma carta no tabuleiro (equivalente à carta-chave do jogo).
 */
enum class CorCarta {
    /** Carta pertencente à equipe 1 (time laranja). */
    EQUIPE_1,

    /** Carta pertencente à equipe 2 (time verde). */
    EQUIPE_2,

    /** Carta neutra; revelá-la não pontua e encerra o turno atual. */
    NEUTRA,

    /** Carta assassino (bomba); revelá-la encerra a partida com derrota imediata da equipe da vez. */
    ASSASSINO
}