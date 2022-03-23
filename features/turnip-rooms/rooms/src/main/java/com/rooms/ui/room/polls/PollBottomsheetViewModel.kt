package com.rooms.ui.room.polls

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.network.data.poll.*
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

class PollBottomsheetViewModel(val context: Application) : AndroidViewModel(context) {

    private val repository = ApiClient(context)
    private val coroutineContext: CoroutineContext get() = Job() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    //add room poll
    private val _submitPollResponse: MutableLiveData<StatefulResult<Any>> =
        MutableLiveData()
    val submitPollResponse: LiveData<StatefulResult<Any>> get() = _submitPollResponse

    //end poll
    private val _endPollResponse: MutableLiveData<StatefulResult<Any>> =
        MutableLiveData()
    val endPollResponse: LiveData<StatefulResult<Any>> get() = _endPollResponse


    fun submitPollResponse(context: Context, pollId : String, responseId : String) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandler(_submitPollResponse) {
                        repository.submitPollResponse(SubmitPollResponseRequest(PollResponse(pollId,responseId)))
                    }.handleResponse(
                        context
                    )
                Log.d("submitPollResponse", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : submit poll response")
            }
        }
    }

    fun deletePoll(context: Context, pollId: String) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandler(_submitPollResponse) {
                        repository.deletePoll(pollId)
                    }.handleResponse(
                        context
                    )
                Log.d("deletePollResponse", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : delete poll")
            }
        }
    }

    fun endPoll(context: Context, pollId: String) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandler(_endPollResponse) {
                        repository.endPoll(pollId)
                    }.handleResponse(
                        context
                    )
                Log.d("endPollResponse", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : end poll")
            }
        }
    }
}