package com.rooms.ui.personal

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.network.data.roomList.PersonalRoomListResponse
import com.rooms.network.remote.ApiClient
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.ApiConstant
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class PersonalRoomListViewModel(val app: Application) : AndroidViewModel(app) {

    private val repository = ApiClient(app)
    private val coroutineContext: CoroutineContext get() = Job() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    private val _personalRoomList: MutableLiveData<StatefulResult<PersonalRoomListResponse>> =
        MutableLiveData()
    val personalRoomList: LiveData<StatefulResult<PersonalRoomListResponse>> get() = _personalRoomList

    fun getPersonalRoomList() {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandler(_personalRoomList) {
                        repository.getPersonalRoomList()
                    }.handleResponse(
                        app
                    )

            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : api/v1/rooms/personal")

            }
        }
    }
}