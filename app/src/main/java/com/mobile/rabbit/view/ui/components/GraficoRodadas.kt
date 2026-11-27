package com.mobile.rabbit.view.ui.components

import androidx.core.content.ContextCompat
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import com.mobile.rabbit.R
import com.mobile.rabbit.data.model.RodadaModel

private const val BAR_WIDTH = 0.4f
private const val BAR_SPACE = 0.05f
private const val GROUP_SPACE = 0.1f // (0.4 + 0.05) * 2 + 0.1 = 1.0, como o grupo exige

/**
 * Preenche o gráfico com os acertos de cada equipe em cada rodada.
 *
 * Cada rodada vira um grupo de duas barras (laranja e verde). Como cada rodada
 * é jogada por uma equipe só, a barra da outra equipe fica em zero.
 * Convenção de [RodadaModel.equipe]: 0 = laranja, 1 = verde.
 *
 * @param rodadas rodadas da partida (ex.: de `PartidaRepository.observarRodadas`).
 */
fun BarChart.setRodadas(rodadas: List<RodadaModel>) {
    val corLaranja = ContextCompat.getColor(context, R.color.rabbit_orange)
    val corVerde = ContextCompat.getColor(context, R.color.rabbit_green)
    val corTexto = ContextCompat.getColor(context, R.color.on_background)

    setNoDataText(context.getString(R.string.result_chart_empty))
    setNoDataTextColor(ContextCompat.getColor(context, R.color.on_surface_muted))

    if (rodadas.isEmpty()) {
        clear()
        return
    }

    val ordenadas = rodadas.sortedBy { it.numero }
    val usaBase1 = ordenadas.any { it.equipe == 2 }
    val laranja = ArrayList<BarEntry>()
    val verde = ArrayList<BarEntry>()
    ordenadas.forEachIndexed { i, r ->
        val ehLaranja = if (usaBase1) r.equipe == 1 else r.equipe == 0
        val acertosLaranja = if (ehLaranja) r.acertos else r.acertosAdversario
        val acertosVerde = if (!ehLaranja) r.acertos else r.acertosAdversario
        laranja.add(BarEntry(i.toFloat(), acertosLaranja.toFloat()))
        verde.add(BarEntry(i.toFloat(), acertosVerde.toFloat()))
    }

    val inteiros = object : ValueFormatter() {
        override fun getFormattedValue(value: Float): String =
            if (value == 0f) "" else value.toInt().toString()
    }

    fun serie(entradas: List<BarEntry>, nome: Int, cor: Int) =
        BarDataSet(entradas, context.getString(nome)).apply {
            color = cor
            valueTextColor = corTexto
            valueTextSize = 11f
            valueFormatter = inteiros
        }

        data = BarData(
            serie(laranja, R.string.team_orange, corLaranja),
            serie(verde, R.string.team_green, corVerde)
        ).apply { barWidth = BAR_WIDTH }

        val rotulos = ordenadas.map { context.getString(R.string.result_round_short, it.numero) }
        xAxis.apply {
            position = XAxis.XAxisPosition.BOTTOM
            valueFormatter = IndexAxisValueFormatter(rotulos)
            granularity = 1f
            setCenterAxisLabels(true)
            setDrawGridLines(false)
            axisMinimum = 0f
            axisMaximum = ordenadas.size.toFloat()
            setLabelCount(ordenadas.size, false)
            textColor = corTexto
        }

        axisLeft.apply {
            axisMinimum = 0f
            granularity = 1f
            textColor = corTexto
        }

        axisRight.isEnabled = false
        legend.textColor = corTexto
        description.isEnabled = false

        setScaleEnabled(false)
        setTouchEnabled(false)

        groupBars(0f, GROUP_SPACE, BAR_SPACE)
        invalidate()
    }