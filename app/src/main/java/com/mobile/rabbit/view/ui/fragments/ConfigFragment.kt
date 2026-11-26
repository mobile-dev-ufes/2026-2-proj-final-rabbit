package com.mobile.rabbit.view.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.os.LocaleListCompat
import androidx.fragment.app.Fragment
import com.mobile.rabbit.R
import com.mobile.rabbit.databinding.FragmentConfigBinding
import com.mobile.rabbit.utils.Preferencias
import com.mobile.rabbit.view.ui.configurarCabecalho

/**
 * Tela de configurações: escolha de tema (claro, escuro ou do sistema) e de idioma.
 *
 * O tema fica salvo em [Preferencias]; o idioma é guardado pelo próprio AppCompat.
 */
class ConfigFragment : Fragment() {

    private var _binding: FragmentConfigBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentConfigBinding.inflate(inflater, container, false)
        return binding.root
    }

    /**
     * Mostra a opção atual de cada grupo e liga os toques nas opções.
     *
     * @param view view raiz do Fragment.
     * @param savedInstanceState estado salvo do Fragment, se existir.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        configurarCabecalho(
            binding.cabecalho,
            R.string.settings_title,
            comMenu = true
        )
        configurarTema()
        configurarIdioma()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    /**
     * Destaca o tema salvo e aplica o novo tema quando o usuário escolhe outro.
     */
    private fun configurarTema() {
        val opcoes = mapOf(
            binding.optThemeLight to AppCompatDelegate.MODE_NIGHT_NO,
            binding.optThemeDark to AppCompatDelegate.MODE_NIGHT_YES,
            binding.optThemeSystem to AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        )
        val temaAtual = Preferencias.obterTema(requireContext())
        val selecionada = opcoes.entries.firstOrNull { it.value == temaAtual }?.key
            ?: binding.optThemeSystem
        destacarOpcao(opcoes.keys, selecionada)

        opcoes.forEach { (viewOpcao, modo) ->
            viewOpcao.setOnClickListener {
                if (modo != Preferencias.obterTema(requireContext())) {
                    Preferencias.salvarTema(requireContext(), modo)
                    AppCompatDelegate.setDefaultNightMode(modo)
                }
            }
        }
    }

    /**
     * Destaca o idioma em uso e troca o idioma do app quando o usuário escolhe outro.
     */
    private fun configurarIdioma() {
        val opcoes = mapOf(binding.optLangPt to "pt", binding.optLangEn to "en")
        val idiomaAtual = idiomaEmUso()
        destacarOpcao(opcoes.keys, opcoes.entries.first { it.value == idiomaAtual }.key)

        opcoes.forEach { (viewOpcao, idioma) ->
            viewOpcao.setOnClickListener {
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
     * @param opcoes coleção de views do grupo.
     * @param selecionada view da opção atual.
     */
    private fun destacarOpcao(opcoes: Collection<TextView>, selecionada: TextView) {
        opcoes.forEach { opcao ->
            val ativa = opcao == selecionada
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
