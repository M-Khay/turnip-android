package gg.turnip.streamer.network.remote

import android.content.Context
import android.util.Log
import retrofit2.Response
open class DownloadResponseHandler<out T>(private val response: Response<T>) {

    fun handleResponse(context: Context): T? {
        val contentLength = response.headers().get("Content-Length")?.toLong() ?: 0
        if (contentLength != response.raw().body()?.contentLength() ) {
            return null
        }
        when (response.code()) {
            200 -> {
                return response.body()
            }
            201 -> {
                return response.body()
            }
            401 -> {
                try {
                    //AuthUtils.clearAccessToken()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                return null
            }
            400 -> {
                try {
                    Log.e("ResponseHandler", "handleResponse: 400", )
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
                    Log.e("ResponseHandler", "handleResponse: ", )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                return null
            }
        }
    }

}