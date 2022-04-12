package com.rooms.ui.room.polls

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.network.data.editroom.HostNoteData
import com.rooms.network.data.editroom.UpdateHostNote
import com.rooms.network.data.poll.AddPollData
import com.rooms.network.data.poll.AddPollRequest
import com.rooms.network.data.poll.PollOption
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

class AddPollViewModel(val context: Application) : AndroidViewModel(context) {

    private val repository = ApiClient(context)
    private val coroutineContext: CoroutineContext get() = Job() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    //add room poll
    private val _addPollResponse: MutableLiveData<StatefulResult<Any>> =
        MutableLiveData()
    val addPollResponse: LiveData<StatefulResult<Any>> get() = _addPollResponse


    fun addPoll(context: Context,roomId : String, clubId : String, title : String, description : String, options : List<PollOption>) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandler(_addPollResponse) {
                        repository.addPoll(AddPollData(AddPollRequest(roomId,clubId,title,description, options)))
                    }.handleResponse(
                        context
                    )
                Log.d("AddPollResponse", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : /api/v1/poll")

            }
        }
    }
}