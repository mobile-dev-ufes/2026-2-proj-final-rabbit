package com.mobile.rabbit.data.model

/**
 * Cartas encontradas por cada equipe em uma rodada.
 *
 * Soma os acertos da equipe da vez com as cartas dela que o adversário revelou por engano.
 * Por isso a soma de uma equipe em todas as rodadas é o total de cartas dela reveladas na
 * partida: o mesmo número do placar da tela de resultado.
 *
 * É a fonte única do gráfico da tela e do PDF.
 *
 * @property numero número da rodada, a partir de 1.
 * @property laranja cartas da equipe laranja reveladas na rodada.
 * @property verde cartas da equipe verde reveladas na rodada.
 */
data class AcertosDaRodada(val numero: Int, val laranja: Int, val verde: Int)

/**
 * Converte as rodadas do banco nos acertos de cada equipe, em ordem de rodada.
 *
 * Convenção de [RodadaModel.equipe]: 1 = laranja, 2 = verde. Os acertos de uma rodada são da
 * equipe que jogou; [RodadaModel.acertosAdversario] são cartas da outra equipe.
 *
 * @return uma entrada por rodada, ordenada por número.
 */
fun List<RodadaModel>.paraAcertosDaRodada(): List<AcertosDaRodada> =
    sortedBy { it.numero }.map { r ->
        if (r.equipe == 1) AcertosDaRodada(r.numero, r.acertos, r.acertosAdversario)
        else AcertosDaRodada(r.numero, r.acertosAdversario, r.acertos)
    }
