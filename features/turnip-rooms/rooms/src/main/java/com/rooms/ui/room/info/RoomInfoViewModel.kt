package com.rooms.ui.room.info

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.network.data.registration.EndRegistrationRequest
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.remote.ApiClient
import com.rooms.network.remote.ApiConstant
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class RoomInfoViewModel(context : Application) :AndroidViewModel(context){
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)
    private val repository = ApiClient(context)

    val _roomDetails: MutableLiveData<StatefulResult<RoomDetailsResponse>> =
        MutableLiveData()
    val roomDetails: LiveData<StatefulResult<RoomDetailsResponse>> get() = _roomDetails


    fun endRoomRegistration(endRegistrationRequest: EndRegistrationRequest,roomId: String, context: Context){
        scope.launch(ApiConstant.context) {
            StatefulResponseHandler(_roomDetails) {
                repository.endRoomRegistration(endRegistrationRequest,roomId)
            }.handleResponse(
                context
            )
        }

    }
}