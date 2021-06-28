package com.rooms.ui.room.registration

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.network.data.registration.DoRegistrationResponse
import com.rooms.network.data.registration.DoRoomRegistrationRequest
import com.rooms.network.remote.ApiClient
import com.rooms.network.remote.ApiConstant
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.utils.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class RoomRegistrationViewModel(val context: Application) : AndroidViewModel(context) {
    private val parentJob = SupervisorJob()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)
    private val repository = ApiClient(context)


    val _roomRegistrationResponse: MutableLiveData<StatefulResult<DoRegistrationResponse>> =
        MutableLiveData()
    val roomRegistrationResponse: LiveData<StatefulResult<DoRegistrationResponse>> get() = _roomRegistrationResponse

    fun doRoomRegistration(
        roomRegistrationRequest: DoRoomRegistrationRequest,
        context: Context
    ) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandler(_roomRegistrationResponse) {
                        repository.doRoomRegistration(roomRegistrationRequest)
                    }.handleResponse(
                        context
                    )
                Log.d("RoomsDetailsResponse", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : api/v1/order/")

            }
        }
    }

}