package com.rooms.ui.room.donation

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.network.data.donation.SendDonationRequest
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class SendDonationViewModel(context: Application) : AndroidViewModel(context) {
    private val repository = ApiClient(context)
    private val coroutineContext: CoroutineContext get() = Job() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)


    val _roomRegistrationResponse: MutableLiveData<StatefulResult<DoRegistrationResponse>> =
        MutableLiveData()
    val roomRegistrationResponse: LiveData<StatefulResult<DoRegistrationResponse>> get() = _roomRegistrationResponse

    fun sendDonation(
        sendDonationRequest: SendDonationRequest,
        context: Context
    ) {
        scope.launch(ApiConstant.context) {
            try{


            val data =
                StatefulResponseHandler(_roomRegistrationResponse) {
                    repository.sendDonation(sendDonationRequest)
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