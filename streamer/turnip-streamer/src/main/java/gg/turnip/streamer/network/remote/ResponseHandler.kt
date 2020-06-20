package gg.turnip.streamer.network.remote

import `in`.tradelab.android.util.Config
import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs
import org.json.JSONObject
import retrofit2.Response
import java.util.prefs.PreferenceChangeEvent

class ResponseHandler<out T>(private val response: Response<T>) {

    fun handleResponse(context: Context): T? {
        when (response.code()) {
            200 -> {
                return response.body()
            }
            201 -> {
                return response.body()
            }
            401 -> {
                try {
                    val jsonObject = JSONObject(response.errorBody().toString())
                    Config.showToast(jsonObject.getString("message"), context)
                    //Remove FB and Youtube auth tokens
                    Prefs.remove(Constants.YOUTUBE_AUTH_TOKEN)
                    Prefs.remove(Constants.FB_AUTH_TOKEN)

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
            500 -> {
                return null
            }
            404 -> {
                return null
            }
            502 -> {
                return null
            }
            else -> return null
        }
    }
}