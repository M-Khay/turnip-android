package com.rooms.ui.room.polls

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.network.data.poll.PollSummaryResponse
import com.rooms.network.remote.ApiClient
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.ApiConstant
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.utils.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class PollsResponseViewModel(val context: Application) : AndroidViewModel(context) {

    private val repository = ApiClient(context)
    private val coroutineContext: CoroutineContext get() = Job() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)


    private val _pollDetailsResponse: MutableLiveData<StatefulResult<PollSummaryResponse>> =
        MutableLiveData()

    val pollDetailsResponse: LiveData<StatefulResult<PollSummaryResponse>> get() = _pollDetailsResponse


    fun fetchPollsSummary(context: Context, pollId : String) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandler(_pollDetailsResponse) {
                        repository.getPollSummary(pollId)
                    }.handleResponse(
                        context
                    )
                Log.d("fetchPollsSummary", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API :f etchPollsSummary")
            }
        }
    }

}
