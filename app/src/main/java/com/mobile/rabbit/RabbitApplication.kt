package com.mobile.rabbit

import android.app.Application
import com.mobile.rabbit.utils.Preferencias

/**
 * Classe de aplicação do RABBIT.
 *
 * Aplica o tema (claro, escuro ou do sistema) salvo pelo usuário antes de qualquer tela abrir.
 */
class RabbitApplication : Application() {

    /** Reaplica o tema salvo nas preferências ao iniciar o processo do app. */
    override fun onCreate() {
        super.onCreate()
        Preferencias.aplicarTemaSalvo(this)
    }
}
