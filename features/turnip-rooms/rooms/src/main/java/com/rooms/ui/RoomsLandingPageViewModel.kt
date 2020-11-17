package com.rooms.ui

import android.app.Application
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import com.rooms.network.remote.ApiClient
import gg.turnip.streamer.network.enitity.UserInfo
import gg.turnip.streamer.network.remote.ApiConstant
import gg.turnip.streamer.network.remote.ResponseHandler
import gg.turnip.streamer.utils.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class RoomsLandingPageViewModel(private val context : Application ) : AndroidViewModel(context){

    private val repository = ApiClient(context)
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    fun getRoomsList(activity: FragmentActivity) {
        scope.launch(ApiConstant.context) {
            val data =
                ResponseHandler(repository.getRoomsList()).handleResponse(
                    activity
                )

            Log.d("RoomsListRespoinse",data.toString())
        }
    }
}