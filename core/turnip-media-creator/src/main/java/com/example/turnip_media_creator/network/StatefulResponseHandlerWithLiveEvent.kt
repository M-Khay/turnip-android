package com.example.turnip_media_creator.network

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.google.gson.Gson
import gg.turnip.auth.helper.Util
import gg.turnip.auth.util.AuthUtils
import retrofit2.Response


class StatefulResponseHandlerWithLiveEvent<out T >(private val taskStatefulResult : MutableLiveData<StatefulResult<LiveEvent<T>>>, private val task : suspend () -> Response<T>) {

     suspend fun handleResponse(context: Context) {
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
                         taskStatefulResult.postValue(Failed(null, "error 401", false))
                         Util.launchOnboarding(context)
                     } catch (e: Exception) {
                         e.printStackTrace()
                     }
                 }
                 400 -> {
                     try {

                         taskStatefulResult.postValue(Failed(null, "error 400", false))
                     } catch (e: Exception) {
                         e.printStackTrace()
                         taskStatefulResult.postValue(Failed(e, null, false))
                     }
                 }
                 /* 500 -> {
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
                         taskStatefulResult.postValue(Failed(null, "something went wrong", false))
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
         }
    }

}