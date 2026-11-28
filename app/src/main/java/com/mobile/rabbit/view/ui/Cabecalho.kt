package com.mobile.rabbit.view.ui

import androidx.annotation.StringRes
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import com.mobile.rabbit.databinding.LayoutCabecalhoBinding

/**
 * Configura o cabeçalho reutilizável (`layout_cabecalho`) de um Fragment.
 *
 * Com [comMenu] verdadeiro, o título fica à esquerda e o ícone de menu à direita abre o
 * *drawer* da [PreparacaoActivity]. Caso contrário, a seta de voltar fica à esquerda e
 * volta uma tela no grafo de navegação.
 *
 * @param cabecalho binding do `<include>` do cabeçalho.
 * @param titulo recurso de string com o título da tela; `0` deixa o título vazio.
 * @param comMenu `true` para mostrar o ícone de menu em vez da seta de voltar.
 * @param aoVoltar ação da seta de voltar; por padrão volta uma tela, e telas de partida em
 * andamento passam o diálogo de confirmação de saída.
 */
fun Fragment.configurarCabecalho(
    cabecalho: LayoutCabecalhoBinding,
    @StringRes titulo: Int = 0,
    comMenu: Boolean = false,
    aoVoltar: () -> Unit = { voltar() }
) {
    val botaoVoltar = cabecalho.cabecalhoVoltar
    val botaoMenu = cabecalho.cabecalhoMenu
    val textoTitulo = cabecalho.cabecalhoTitulo

    if (titulo != 0) textoTitulo.setText(titulo) else textoTitulo.text = ""
    botaoVoltar.isVisible = !comMenu
    botaoMenu.isVisible = comMenu

    if (comMenu) {
        textoTitulo.setPaddingRelative(0, 0, 0, 0)
        botaoMenu.setOnClickListener { (activity as? PreparacaoActivity)?.abrirDrawer() }
    } else {
        botaoVoltar.setOnClickListener { aoVoltar() }
    }
}
