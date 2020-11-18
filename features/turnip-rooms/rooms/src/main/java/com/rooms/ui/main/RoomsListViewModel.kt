package com.rooms.ui.main

import android.app.Application
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.network.remote.ApiClient
import gg.turnip.streamer.network.remote.ApiConstant
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.utils.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class RoomsListViewModel(private val context : Application ) : AndroidViewModel(context){

    private val repository = ApiClient(context)
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)


    val _roomsList  = MutableLiveData<StatefulResult<RoomsList>>()
    val roomsList  : LiveData<StatefulResult<RoomsList>>
        get() = _roomsList

    fun getRoomsList(activity: FragmentActivity) {
        scope.launch(ApiConstant.context) {
            val data =
                StatefulResponseHandler(_roomsList){repository.getRoomsList()}.handleResponse(
                    activity
                )

            Log.d("RoomsListResponse", data.toString())
        }
    }
}