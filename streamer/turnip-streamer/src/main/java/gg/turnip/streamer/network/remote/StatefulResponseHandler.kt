package gg.turnip.streamer.network.remote

import android.content.Context
import android.util.Log
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.MutableLiveData
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import gg.turnip.auth.helper.Util.launchOnboarding
import gg.turnip.auth.util.AuthUtils
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamerError.ErrorParam
import gg.turnip.streamer.utils.Config
import retrofit2.Response


class StatefulResponseHandler<out T>(
    private val taskStatefulResult: MutableLiveData<StatefulResult<T>>,
    private val task: suspend () -> Response<T>
) {
    suspend fun handleResponse(context: Context) {
        taskStatefulResult.postValue(Loading(true))
        try {
            val response = task.invoke()
            when (response.code()) {
                200 -> {
                    response.body()?.let {
                        taskStatefulResult.postValue(Success(it, false))
                    }
                }
                
                201 -> {
                    response.body()?.let {
                        taskStatefulResult.postValue(Success(it, false))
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
                        
                        Config.showToast(
                            errorResponse.errors[0].title + " - " + errorResponse.errors[0].detail,
                            context, api = response.raw().request().url().toString()
                        )
                        launchOnboarding(context)
                    } catch (e: Exception) {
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
                        
                        Config.showToast(
                            errorResponse.errors[0].title + " - " + errorResponse.errors[0].detail,
                            context, api = response.raw().request().url().toString()
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                        taskStatefulResult.postValue(Failed(e, null, false))
                    }
                }
                /*        500 -> {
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
                        Config.showToast(
                            errorResponse.errors[0].title + " - " + errorResponse.errors[0].detail,
                            context, api = response.raw().request().url().toString()
                        )
                    } catch (e: Exception) {
                        taskStatefulResult.postValue(Failed(e, null, false))
                        e.printStackTrace()
                    }
                }
            }
        } catch (networkException: Exception) {
            // In case of any network failure, like no internet connection, Failed state result will posted back to the respective observer
            taskStatefulResult.postValue(
                Failed(
                    networkException,
                    networkException.localizedMessage,
                    false
                )
            )
            Log.e("StatefulResponseHandler", "handleResponse: ", networkException)
        }
    }
    
    suspend fun handleResponse(activity: FragmentActivity) {
        taskStatefulResult.postValue(Loading(true))
        val response = task.invoke()
        when (response.code()) {
            200 -> {
                response.body()?.let {
                    taskStatefulResult.postValue(Success(it, false))
                }
            }
            
            201 -> {
                response.body()?.let {
                    taskStatefulResult.postValue(Success(it, false))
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
                    launchOnboarding(activity)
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
            /*        500 -> {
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
    
    
    @Throws(Exception::class)
    
    suspend fun handleResponseWithCustomExceptionHandling(context: Context) {
        taskStatefulResult.postValue(Loading(true))
        try {
            val response = task.invoke()
            when (response.code()) {
                200 -> {
                    response.body()?.let {
                        taskStatefulResult.postValue(Success(it, false))
                    }
                }
                
                201 -> {
                    response.body()?.let {
                        taskStatefulResult.postValue(Success(it, false))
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
                        
                        Config.showToast(
                            errorResponse.errors[0].title + " - " + errorResponse.errors[0].detail,
                            context, api = response.raw().request().url().toString()
                        )
                        launchOnboarding(context)
                    } catch (e: Exception) {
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
                        
                        Config.showToast(
                            errorResponse.errors[0].title + " - " + errorResponse.errors[0].detail,
                            context, api = response.raw().request().url().toString()
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                        taskStatefulResult.postValue(Failed(e, null, false))
                    }
                }
                /*        500 -> {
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
                        Config.showToast(
                            errorResponse.errors[0].title + " - " + errorResponse.errors[0].detail,
                            context, api = response.raw().request().url().toString()
                        )
                    } catch (e: Exception) {
                        taskStatefulResult.postValue(Failed(e, null, false))
                        e.printStackTrace()
                    }
                }
            }
        } catch (networkException: Exception) {
            // In case of any network failure, like no internet connection, Failed state result will posted back to the respective observer
            taskStatefulResult.postValue(
                Failed(
                    networkException,
                    networkException.localizedMessage,
                    false
                )
            )
            Log.e("StatefulResponseHandler", "handleResponse: ", networkException)
            throw networkException
        }
    }
}