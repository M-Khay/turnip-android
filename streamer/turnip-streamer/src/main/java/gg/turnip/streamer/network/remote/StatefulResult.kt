package gg.turnip.streamer.network.remote

import androidx.annotation.Keep


@Keep
sealed class StatefulResult<out T> {
    abstract val isLoading: Boolean
}
@Keep
data class Success<out T>(val data: T ,  override val isLoading: Boolean) : StatefulResult<T>()
@Keep
data class Cached<out T>(val data: T ,  override val isLoading: Boolean) : StatefulResult<T>()
@Keep
data class Loading(override val isLoading: Boolean) : StatefulResult<Nothing>()
@Keep
data class Failed(val exception: Exception?,val apiErrorMessage : String?, override val isLoading: Boolean) : StatefulResult<Nothing>()
@Keep
data class FailedWithCachedData<out T>(val data: T, val exception: Exception?,val apiErrorMessage : String?, override val isLoading: Boolean) : StatefulResult<T>()

