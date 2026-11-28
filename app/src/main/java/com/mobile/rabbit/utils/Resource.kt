package com.mobile.rabbit.utils

/**
 * Encapsula os estados possíveis de uma operação assíncrona ou consulta de dados observada pela UI.
 * @param T Tipo do dado retornado em caso de sucesso.
 */
sealed class Resource<out T> {
    /** Indica que a operação está em andamento e o resultado ainda não está disponível. */
    object Loading : Resource<Nothing>()

    /** Indica que a operação foi concluída com sucesso, mas não retornou dados (ex: lista vazia). */
    object Empty : Resource<Nothing>()

    /** Indica que a operação foi concluída com êxito, carregando o dado resultante em [data]. */
    data class Success<T>(val data: T) : Resource<T>()

    /** Indica falha na operação, opcionalmente acompanhada da exceção original em [cause]. */
    data class Error(val cause: Throwable?) : Resource<Nothing>()
}