package com.rooms.ui.bottomSheetDialog

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.network.data.editroom.EditRoomInfoRequest
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.remote.ApiClient
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class AddOrEditRoomInfoViewModel(private val context: Application) : AndroidViewModel(context) {
    private val repository = ApiClient(context)
    private val parentJob = Job()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    //update room info
    private val _addOrEditRoomInfo: MutableLiveData<StatefulResult<RoomDetailsResponse>> =
        MutableLiveData()
    val addOrEditRoomInfo: LiveData<StatefulResult<RoomDetailsResponse>> get() = _addOrEditRoomInfo


    fun addOrEditRoomInfo(editRoomInfoRequest: EditRoomInfoRequest, id: String) {
        scope.launch {
            StatefulResponseHandler(_addOrEditRoomInfo) {
                repository.addOrEditRoomInfo(editRoomInfoRequest, id)
            }.handleResponse(
                context
            )
        }

    }
}