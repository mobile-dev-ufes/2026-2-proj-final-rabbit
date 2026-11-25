package com.mobile.rabbit.utils

import java.security.MessageDigest

/**
 * Utilitário para proteger a senha dos espiões mestres.
 * A senha nunca é guardada em texto puro: só o seu hash SHA-256 é salvo e comparado
 */
object Senha {

    /**
     * Calcula o hash SHA-256 de uma senha.
     *
     * Espaços no início e no fim são ignorados.
     *
     * @param senha texto digitado pelo usuário.
     * @return hash em hexadecimal (64 caracteres).
     */
    fun hash(senha: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(senha.trim().toByteArray())
            .joinToString("") { "%02x".format(it) }
}