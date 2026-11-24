package com.mobile.rabbit.view.ui.fragments

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.os.LocaleListCompat
import androidx.fragment.app.Fragment
import com.mobile.rabbit.R
import com.mobile.rabbit.utils.Preferencias
import com.mobile.rabbit.view.ui.configurarCabecalho

/**
 * Tela de configurações: escolha de tema (claro, escuro ou do sistema) e de idioma.
 *
 * O tema fica salvo em [Preferencias]; o idioma é guardado pelo próprio AppCompat.
 */
class ConfigFragment : Fragment(R.layout.fragment_config) {

    /**
     * Mostra a opção atual de cada grupo e liga os toques nas opções.
     *
     * @param view view raiz do Fragment.
     * @param savedInstanceState estado salvo do Fragment, se existir.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        configurarCabecalho(view.findViewById(R.id.cabecalho), R.string.settings_title, comMenu = true)
        configurarTema(view)
        configurarIdioma(view)
    }

    /**
     * Destaca o tema salvo e aplica o novo tema quando o usuário escolhe outro.
     *
     * @param view view raiz do Fragment.
     */
    private fun configurarTema(view: View) {
        val opcoes = mapOf(
            R.id.optThemeLight to AppCompatDelegate.MODE_NIGHT_NO,
            R.id.optThemeDark to AppCompatDelegate.MODE_NIGHT_YES,
            R.id.optThemeSystem to AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        )
        val temaAtual = Preferencias.obterTema(requireContext())
        val selecionada = opcoes.entries.firstOrNull { it.value == temaAtual }?.key
            ?: R.id.optThemeSystem
        destacarOpcao(view, opcoes.keys, selecionada)

        opcoes.forEach { (id, modo) ->
            view.findViewById<View>(id).setOnClickListener {
                if (modo != Preferencias.obterTema(requireContext())) {
                    Preferencias.salvarTema(requireContext(), modo)
                    AppCompatDelegate.setDefaultNightMode(modo)
                }
            }
        }
    }

    /**
     * Destaca o idioma em uso e troca o idioma do app quando o usuário escolhe outro.
     *
     * @param view view raiz do Fragment.
     */
    private fun configurarIdioma(view: View) {
        val opcoes = mapOf(R.id.optLangPt to "pt", R.id.optLangEn to "en")
        val idiomaAtual = idiomaEmUso()
        destacarOpcao(view, opcoes.keys, opcoes.entries.first { it.value == idiomaAtual }.key)

        opcoes.forEach { (id, idioma) ->
            view.findViewById<View>(id).setOnClickListener {
                if (idioma != idiomaEmUso()) {
                    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(idioma))
                }
            }
        }
    }

    /**
     * Descobre o idioma em uso: o escolhido no app ou, sem escolha, o do sistema.
     *
     * @return `"en"` para inglês; qualquer outro idioma cai em `"pt"`.
     */
    private fun idiomaEmUso(): String {
        val escolhidos = AppCompatDelegate.getApplicationLocales()
        val idioma = if (!escolhidos.isEmpty()) {
            escolhidos[0]?.language
        } else {
            resources.configuration.locales[0].language
        }
        return if (idioma == "en") "en" else "pt"
    }

    /**
     * Pinta como selecionada a opção [selecionada] e como normais as demais do grupo.
     *
     * @param view view raiz do Fragment.
     * @param ids ids de todas as opções do grupo.
     * @param selecionada id da opção atual.
     */
    private fun destacarOpcao(view: View, ids: Collection<Int>, selecionada: Int) {
        ids.forEach { id ->
            val opcao = view.findViewById<TextView>(id)
            val ativa = id == selecionada
            opcao.setBackgroundResource(if (ativa) R.drawable.bg_option_selected else R.drawable.bg_option)
            opcao.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    if (ativa) R.color.on_primary else R.color.on_background
                )
            )
        }
    }
}
