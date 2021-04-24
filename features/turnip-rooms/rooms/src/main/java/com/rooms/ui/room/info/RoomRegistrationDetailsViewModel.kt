package com.rooms.ui.room.info

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.network.data.registration.AllRegistrationFieldsResponse
import com.rooms.network.data.registration.CreateRoomRegistrationRequest
import com.rooms.network.data.registration.UpdateItemPriceRequest
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.remote.ApiClient
import com.rooms.network.remote.ApiConstant
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.utils.Log
import kotlinx.coroutines.*
import kotlin.coroutines.CoroutineContext

class RoomRegistrationDetailsViewModel(context: Application) : AndroidViewModel(context) {
    private val parentJob = SupervisorJob()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)
    private val repository = ApiClient(context)


    private val _allRegistrationFields: MutableLiveData<StatefulResult<AllRegistrationFieldsResponse>> =
        MutableLiveData()
    val allRegistrationFields: LiveData<StatefulResult<AllRegistrationFieldsResponse>> get() = _allRegistrationFields

     val _roomDetails: MutableLiveData<StatefulResult<RoomDetailsResponse>> =
        MutableLiveData()
    val roomDetails: LiveData<StatefulResult<RoomDetailsResponse>> get() = _roomDetails

    private val _roomPriceUpdate: MutableLiveData<StatefulResult<RoomDetailsResponse>> =
        MutableLiveData()
    val roomPriceUpdate: LiveData<StatefulResult<RoomDetailsResponse>> get() = _roomPriceUpdate

    fun createRoomRegistration(
        roomId: String?,
        createRoomRegistrationRequest: CreateRoomRegistrationRequest,
        context: Context
    ) {
        scope.launch(ApiConstant.context) {
            val data =
                StatefulResponseHandler(_roomDetails) {
                    repository.createRoomRegistration(roomId, createRoomRegistrationRequest)
                }.handleResponse(
                    context
                )
            Log.d("RoomsDetailsResponse", data.toString())
        }
    }


    fun getAllRegistrationFields(context: Context) {
        scope.launch(ApiConstant.context) {
            val data =
                StatefulResponseHandler(_allRegistrationFields) {
                    repository.getAllRegistrationFields()
                }.handleResponse(
                    context
                )
            Log.d("AllRegistrationFields", data.toString())
        }
    }

    fun updateRoomPrice(
        roomId: String,
        request: UpdateItemPriceRequest,
        context: Context
    ) {
        scope.launch(ApiConstant.context) {
            val data =
                StatefulResponseHandler(_roomDetails) {
                    repository.updateRoomPrice(roomId, request)
                }.handleResponse(
                    context
                )
            Log.d("RoomsDetailsResponse", data.toString())
        }
    }

}