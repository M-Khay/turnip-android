package gg.turnip.streamer.network.remote

import android.content.Context
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.MutableLiveData
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import gg.turnip.auth.helper.Util
import gg.turnip.auth.util.AuthUtils
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamerError.ErrorParam
import gg.turnip.streamer.utils.Config
import gg.turnip.streamer.utils.LiveEvent
import retrofit2.Response


class StatefulResponseHandlerWithLiveEvent<out T>(
    private val taskStatefulResult: MutableLiveData<StatefulResult<LiveEvent<T>>>,
    private val task: suspend () -> Response<T>
) {
    
    suspend fun handleResponse(
        context: Context,
        hasCachedData: Boolean = false,
        cachedData: @UnsafeVariance T? = null
    ) {
        taskStatefulResult.postValue(Loading(true))
        try {
            val response = task.invoke()
            when (response.code()) {
                200 -> {
                    response.body()?.let {
                        taskStatefulResult.postValue(Success(LiveEvent(it), false))
                    }
                    
                }
                
                201 -> {
                    response.body()?.let {
                        taskStatefulResult.postValue(Success(LiveEvent(it), false))
                    }
                    
                }
                
                401 -> {
                    try {
                        AuthUtils.clearAccessToken()
                        val errorResponse: ErrorResponse = Gson().fromJson(
                            response.errorBody()?.string(),
                            object : TypeToken<ErrorResponse>() {}.type
                        )
                        setAppropriateFailedState(
                            cachedData,
                            null,
                            errorResponse.toString(),
                            false,
                            hasCachedData
                        )
                        Config.showToast(
                            errorResponse.errors[0].title + " - " + errorResponse.errors[0].detail,
                            context, api = response.raw().request().url().toString()
                        )
                        Util.launchOnboarding(context)
                    } catch (e: Exception) {
                        setAppropriateFailedState(cachedData, e, e.message, false, hasCachedData)
                        e.printStackTrace()
                    }
                }
                
                400 -> {
                    try {
                        val errorResponse: ErrorResponse = Gson().fromJson(
                            response.errorBody()?.string(),
                            object : TypeToken<ErrorResponse>() {}.type
                        )
                        setAppropriateFailedState(
                            cachedData,
                            null,
                            errorResponse.toString(),
                            false,
                            hasCachedData
                        )
                        Config.showToast(
                            errorResponse.errors[0].title + " - " + errorResponse.errors[0].detail,
                            context, api = response.raw().request().url().toString()
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                        setAppropriateFailedState(cachedData, e, e.message, false, hasCachedData)
                    }
                }
                /*500 -> {
                       return null
                   }
                   404 -> {
                       return null
                   }
                   502 -> {
                       return null
                }*/
                else -> {
                    try {
                        val errorResponse: ErrorResponse = Gson().fromJson(
                            response.errorBody()?.string(),
                            object : TypeToken<ErrorResponse>() {}.type
                        )
                        setAppropriateFailedState(
                            cachedData,
                            null,
                            errorResponse.toString(),
                            false,
                            hasCachedData
                        )
                        Config.showToast(
                            errorResponse.errors[0].title + " - " + errorResponse.errors[0].detail,
                            context, api = response.raw().request().url().toString()
                        )
                    } catch (e: Exception) {
                        setAppropriateFailedState(
                            cachedData,
                            e,
                            e.message.toString(),
                            false,
                            hasCachedData
                        )
                        e.printStackTrace()
                    }
                }
            }
        } catch (networkException: RetrofitInternetCheckInterceptor.NetworkException) {
            // In case of any network failure, like no internet connection,
            // Failed state result will posted back to the respective observer
            setAppropriateFailedState(
                cachedData,
                networkException,
                networkException.localizedMessage.toString(),
                false,
                hasCachedData
            )

//             taskStatefulResult.postValue(
//                 Failed(
//                     networkException,
//                     networkException.localizedMessage,
//                     false
//                 )
//             )
        }
    }
    
    private fun setAppropriateFailedState(
        cachedData: T?,
        exception: Exception?,
        message: String?,
        isLoading: Boolean,
        hasCachedData: Boolean
    ) {
        if (hasCachedData) {
            cachedData?.let {
                taskStatefulResult.postValue(
                    FailedWithCachedData(
                        LiveEvent(it),
                        null,
                        message,
                        isLoading
                    )
                )
            }
        } else {
            taskStatefulResult.postValue(Failed(null, message, isLoading))
        }
    }
    
    suspend fun handleResponse(activity: FragmentActivity) {
        taskStatefulResult.postValue(Loading(true))
        val response = task.invoke()
        when (response.code()) {
            200 -> {
                response.body()?.let {
                    taskStatefulResult.postValue(Success(LiveEvent(it), false))
                }
            }
            
            201 -> {
                response.body()?.let {
                    taskStatefulResult.postValue(Success(LiveEvent(it), false))
                }
            }
            
            401 -> {
                try {
                    AuthUtils.clearAccessToken()
                    
                    val errorResponse: ErrorResponse = Gson().fromJson(
                        response.errorBody()?.string(),
                        object : TypeToken<ErrorResponse>() {}.type
                    )
                    taskStatefulResult.postValue(Failed(null, errorResponse.toString(), false))
                    Config.showErrorBottomSheet(
                        ErrorParam(
                            errorResponse.errors[0].title,
                            errorResponse.errors[0].detail,
                            "OK",
                            errorResponse.errors[0].ctas
                        ),
                        activity
                    )
                } catch (e: Exception) {
                    taskStatefulResult.postValue(Failed(e, null, false))
                    e.printStackTrace()
                }
            }
            
            400 -> {
                try {
                    val errorResponse: ErrorResponse = Gson().fromJson(
                        response.errorBody()?.string(),
                        object : TypeToken<ErrorResponse>() {}.type
                    )
                    taskStatefulResult.postValue(Failed(null, errorResponse.toString(), false))
                    Config.showErrorBottomSheet(
                        ErrorParam(
                            errorResponse.errors[0].title,
                            errorResponse.errors[0].detail,
                            "OK",
                            errorResponse.errors[0].ctas
                        
                        ),
                        activity
                    )
                } catch (e: Exception) {
                    taskStatefulResult.postValue(Failed(e, null, false))
                    e.printStackTrace()
                }
            }
            /*     500 -> {
                        return null
                    }
                    404 -> {
                        return null
                    }
                    502 -> {
                        return null
                    }*/
            else -> {
                try {
                    val errorResponse: ErrorResponse = Gson().fromJson(
                        response.errorBody()?.string(),
                        object : TypeToken<ErrorResponse>() {}.type
                    )
                    taskStatefulResult.postValue(Failed(null, errorResponse.toString(), false))
                    Config.showErrorBottomSheet(
                        ErrorParam(
                            errorResponse.errors[0].title,
                            errorResponse.errors[0].detail,
                            "OK",
                            errorResponse.errors[0].ctas
                        ),
                        activity
                    )
                } catch (e: Exception) {
                    taskStatefulResult.postValue(Failed(e, null, false))
                    e.printStackTrace()
                }
            }
        }
    }
}