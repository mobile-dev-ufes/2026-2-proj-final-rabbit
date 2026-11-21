package com.mobile.rabbit.utils

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

/**
 * Acesso às preferências simples do usuário (por enquanto, apenas o tema do app).
 *
 * O idioma não é guardado aqui: o AppCompat o persiste sozinho
 * (veja `AppLocalesMetadataHolderService` no manifesto).
 */
object Preferencias {

    private const val ARQUIVO = "rabbit_preferencias"
    private const val CHAVE_TEMA = "tema"

    /**
     * Lê o modo de tema salvo.
     *
     * @param contexto contexto usado para abrir o arquivo de preferências.
     * @return um dos valores `AppCompatDelegate.MODE_NIGHT_*`; por padrão, o tema do sistema.
     */
    fun obterTema(contexto: Context): Int =
        contexto.getSharedPreferences(ARQUIVO, Context.MODE_PRIVATE)
            .getInt(CHAVE_TEMA, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)

    /**
     * Salva o modo de tema escolhido.
     *
     * @param contexto contexto usado para abrir o arquivo de preferências.
     * @param modo um dos valores `AppCompatDelegate.MODE_NIGHT_*`.
     */
    fun salvarTema(contexto: Context, modo: Int) {
        contexto.getSharedPreferences(ARQUIVO, Context.MODE_PRIVATE)
            .edit()
            .putInt(CHAVE_TEMA, modo)
            .apply()
    }

    /**
     * Aplica ao app o tema salvo.
     *
     * @param contexto contexto usado para ler as preferências.
     */
    fun aplicarTemaSalvo(contexto: Context) {
        AppCompatDelegate.setDefaultNightMode(obterTema(contexto))
    }
}
