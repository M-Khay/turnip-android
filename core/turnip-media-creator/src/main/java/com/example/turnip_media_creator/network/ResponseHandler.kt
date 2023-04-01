package com.example.turnip_media_creator.network

import android.content.Context
import android.util.Log
import gg.turnip.auth.util.AuthUtils
import retrofit2.Response

open class ResponseHandler<out T>(private val response: Response<T>) {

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