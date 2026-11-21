package com.mobile.rabbit.view.ui

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import com.mobile.rabbit.R

/**
 * Configura o cabeçalho reutilizável (`layout_cabecalho`) de um Fragment.
 *
 * Com [comMenu] verdadeiro, o título fica à esquerda e o ícone de menu à direita abre o
 * *drawer* da [PreparacaoActivity]. Caso contrário, a seta de voltar fica à esquerda e
 * volta uma tela no grafo de navegação.
 *
 * @param cabecalho view raiz do `<include>` do cabeçalho.
 * @param titulo recurso de string com o título da tela; `0` deixa o título vazio.
 * @param comMenu `true` para mostrar o ícone de menu em vez da seta de voltar.
 */
fun Fragment.configurarCabecalho(
    cabecalho: View,
    @StringRes titulo: Int = 0,
    comMenu: Boolean = false
) {
    val botaoVoltar = cabecalho.findViewById<ImageView>(R.id.cabecalho_voltar)
    val botaoMenu = cabecalho.findViewById<ImageView>(R.id.cabecalho_menu)
    val textoTitulo = cabecalho.findViewById<TextView>(R.id.cabecalho_titulo)

    if (titulo != 0) textoTitulo.setText(titulo) else textoTitulo.text = ""
    botaoVoltar.isVisible = !comMenu
    botaoMenu.isVisible = comMenu

    if (comMenu) {
        textoTitulo.setPaddingRelative(0, 0, 0, 0)
        botaoMenu.setOnClickListener { (activity as? PreparacaoActivity)?.abrirDrawer() }
    } else {
        botaoVoltar.setOnClickListener { voltar() }
    }
}
