package com.mobile.rabbit.utils

/** Estados que a tela observa: carregando, lista vazia, sucesso ou erro. */
sealed class Resource<out T> {
    object Loading : Resource<Nothing>()
    object Empty : Resource<Nothing>()
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(val cause: Throwable?) : Resource<Nothing>()
}