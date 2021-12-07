package com.rooms.ui.room.report

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.network.data.donation.SendDonationRequest
import com.rooms.network.data.registration.DoRegistrationResponse
import com.rooms.network.remote.ApiClient
import com.rooms.network.remote.ApiConstant
import com.rooms.network.reportUser.ReportUserRequest
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.utils.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import kotlin.coroutines.CoroutineContext

class RoomUserReportViewModel(context: Application): AndroidViewModel(context ) {
    private val repository = ApiClient(context)
    private val coroutineContext: CoroutineContext get() = Job() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)



    val _reportUserResponse: MutableLiveData<StatefulResult<ResponseBody>> =
        MutableLiveData()
    val reportUserResponse: LiveData<StatefulResult<ResponseBody>> get() = _reportUserResponse

    fun reportUser(
        reportUserRequest: ReportUserRequest,
        roomId: String,
        memberId:String,
        context: Context
    ) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandler(_reportUserResponse) {
                        repository.reportUser(roomId,memberId,reportUserRequest)
                    }.handleResponse(
                        context
                    )
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : api/v1/report/")

            }
        }
    }

}