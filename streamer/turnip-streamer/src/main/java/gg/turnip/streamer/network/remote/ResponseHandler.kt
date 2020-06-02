package gg.turnip.streamer.network.remote

import `in`.tradelab.android.util.Config
import android.content.Context
import org.json.JSONObject
import retrofit2.Response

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

                } catch (e: Exception) {
                    e.printStackTrace()
                }
                return null
            }
            400 -> {
                try {
                    val jsonObject = JSONObject(response.errorBody().toString())
                    Config.showToast(jsonObject.getString("message"), context)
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