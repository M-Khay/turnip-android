package gg.turnip.streamer.ui.kyc

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.data.kyc.KYCDetailsResponse
import gg.turnip.streamer.network.data.kyc.KYCMetaData
import gg.turnip.streamer.network.remote.ApiClient
import gg.turnip.streamer.network.remote.ApiConstant
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.utils.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import kotlin.coroutines.CoroutineContext

class KYCViewModel(val context: Application) : AndroidViewModel(context) {

    private val repository = ApiClient(context)
    private val coroutineContext: CoroutineContext get() = Job() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    private val _registrationResponse: MutableLiveData<StatefulResult<ResponseBody>> =
        MutableLiveData()
    val registrationResponse: LiveData<StatefulResult<ResponseBody>> get() = _registrationResponse

    private val _fetchDetailsResponse: MutableLiveData<StatefulResult<KYCDetailsResponse>> =
        MutableLiveData()
    val fetchKYCDetails: LiveData<StatefulResult<KYCDetailsResponse>> get() = _fetchDetailsResponse

    fun registerUserForKYC(meta: KYCMetaData) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandler(_registrationResponse) {
                        repository.registerForKYC(meta)
                    }.handleResponse(
                        context
                    )
                Log.d("registerUserForKYC", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : /api/v1/users/kyc")

            }
        }
    }

    fun fetchKYCDetails() {
        scope.launch(ApiConstant.context) {
            val data =
                StatefulResponseHandler(_fetchDetailsResponse) {
                    repository.getKYCData()
                }.handleResponse(
                    context
                )
            Log.d("fetchKYCDetails", data.toString())
        }
    }


}