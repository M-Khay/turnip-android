package gg.turnip.streamer.network.remote

import gg.turnip.streamer.utils.Config
import android.content.Context
import android.util.Log
import androidx.fragment.app.FragmentActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import gg.turnip.auth.helper.Util
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamerError.ErrorParam
import gg.turnip.auth.util.AuthUtils
import retrofit2.Response

open class ResponseHandler<out T>(private val response: Response<T>) {

    fun handleResponse(context: Context): T? {
        try {
            when (response.code()) {
                200 -> {
                    return response.body()
                }
                201 -> {
                    return response.body()
                }
                401 -> {
                    try {
                        AuthUtils.clearAccessToken()
                        val errorResponse: ErrorResponse = Gson().fromJson(
                            response.errorBody()?.string(),
                            object : TypeToken<ErrorResponse>() {}.type
                        )
                        Config.showToast(
                            errorResponse.errors[0].title + " - " + errorResponse.errors[0].detail,
                            context
                        )
                        Util.launchOnboarding(context)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    return null
                }
                400 -> {
                    try {
                        val errorResponse: ErrorResponse = Gson().fromJson(
                            response.errorBody()?.string(),
                            object : TypeToken<ErrorResponse>() {}.type
                        )
                        Config.showToast(
                            errorResponse.errors[0].title + " - " + errorResponse.errors[0].detail,
                            context
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    return null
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
                        Config.showToast(
                            errorResponse.errors[0].title + " - " + errorResponse.errors[0].detail,
                            context
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    return null
                }
            }
        } catch (e : java.lang.Exception) {
            Log.e("ResponseHandler", "handleResponse: ", e)
            return null
        }
    }

    fun handleResponse(activity: FragmentActivity): T? {
        try {
            when (response.code()) {
                200 -> {
                    return response.body()
                }
                201 -> {
                    return response.body()
                }
                401 -> {
                    try {
                        AuthUtils.clearAccessToken()

                        val errorResponse: ErrorResponse = Gson().fromJson(
                            response.errorBody()?.string(),
                            object : TypeToken<ErrorResponse>() {}.type
                        )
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
                        e.printStackTrace()
                    }
                    return null
                }
                308 -> {
                    return response.body()
                }
                400 -> {
                    try {
                        val errorResponse: ErrorResponse = Gson().fromJson(
                            response.errorBody()?.string(),
                            object : TypeToken<ErrorResponse>() {}.type
                        )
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
                        e.printStackTrace()
                    }
                    return null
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
                        e.printStackTrace()
                    }
                    return null
                }
            }

        } catch (e : Exception) {
            Log.e("ResponseHandler", "handleResponse: ",e )
            return null
        }
    }
}