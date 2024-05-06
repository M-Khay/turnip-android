package gg.turnip.streamer.network.remote

import android.content.Context
import android.util.Log
import androidx.fragment.app.FragmentActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import gg.turnip.auth.helper.Util
import gg.turnip.auth.util.AuthUtils
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamerError.ErrorParam
import gg.turnip.streamer.utils.Config
import retrofit2.Response

@Deprecated("API calls done using this class methods can crash the application " +
        "when there is no internet unless you wrap your API call withing try n catch block ," +
        "as the retorfit throws 'NetworkException'" +
        " Use new class 'StatefulResponseHandler'")
open class ResponseHandler<out T : Any>(private val response: Response<T>) {

    @Throws(RetrofitInternetCheckInterceptor.NetworkException::class)
    fun handleResponse(context: Context): T? {
        try {
            Config.logResponse(response)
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
        } catch (e : RetrofitInternetCheckInterceptor.NetworkException) {
            Log.e("ResponseHandler", "handleResponse: ", e)
            return null
        }
    }

    fun handleResponse(activity: FragmentActivity): T? {
        try {
            Config.logResponse(response)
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

        } catch (e : RetrofitInternetCheckInterceptor.NetworkException) {
            Log.e("ResponseHandler", "handleResponse: ",e )
            return null
        }
    }
}