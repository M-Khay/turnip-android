package com.example.turnip_media_creator.network

sealed class StatefulResult<out T> {
    abstract val isLoading: Boolean
}

data class Success<out T>(val data: T ,  override val isLoading: Boolean) : StatefulResult<T>()
data class Loading(override val isLoading: Boolean) : StatefulResult<Nothing>()
data class Failed(val exception: Exception?,val apiErrorMessage : String?, override val isLoading: Boolean) : StatefulResult<Nothing>()

