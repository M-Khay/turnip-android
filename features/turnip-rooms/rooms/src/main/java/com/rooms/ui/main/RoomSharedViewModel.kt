package com.rooms.ui.main

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.appState.PusherEventListener
import com.rooms.network.data.clubdetail.AddBestiesRequestBody
import com.rooms.network.data.clubdetail.FollowProfileActionResponse
import com.rooms.network.data.clubdetail.FollowProfileResponse
import com.rooms.network.data.notificaton.FollowActionRequest
import com.rooms.network.data.pusher.RoomPusherEvent
import com.rooms.network.remote.ApiClient
import gg.turnip.auth.util.Prefs
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.ApiConstant
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResponseHandlerWithLiveEvent
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.LiveEvent
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.disposables.Disposable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import kotlin.coroutines.CoroutineContext

class RoomSharedViewModel(val context: Application) : AndroidViewModel(context) {

    var pusherRoomEvent :MutableLiveData<LiveEvent<RoomPusherEvent>> = MutableLiveData(LiveEvent(
        RoomPusherEvent("","",0,null)
    ))

    private var roomEventDisposable : Disposable

    private val _addBestieResponse: MutableLiveData<StatefulResult<ResponseBody>> =
        MutableLiveData()
    val addBestieResponse: LiveData<StatefulResult<ResponseBody>> get() = _addBestieResponse

    init {
        Log.d(TAG, "RoomSharedViewModel : created ")
        roomEventDisposable  = PusherEventListener.getRoomPusherEventObservable()
            .observeOn(AndroidSchedulers.mainThread()).subscribe {
            pusherRoomEvent.postValue(LiveEvent(it))
        }
    }

    fun subscribeToRoomEvents(channelList: Set<String>) {
        PusherEventListener.subscribeToRoomEvents(channelList)
    }

    override fun onCleared() {
        super.onCleared()
        roomEventDisposable.dispose()
    }

    fun subscribeToSavedRoomChannels() {
        val channels = Prefs.getStringSet(Constants.ROOM_PUSHER_CHANNELS,null)
        channels?.let {
            subscribeToRoomEvents(it)
        }
    }

    private val repository = ApiClient(context)
    private val coroutineContext: CoroutineContext get() = Job() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    //follow club
    private val _followClubResponse: MutableLiveData<StatefulResult<LiveEvent<FollowProfileResponse>>> =
        MutableLiveData()
    val followClubResponse: LiveData<StatefulResult<LiveEvent<FollowProfileResponse>>> get() = _followClubResponse

    //follow action
    private val _followActionResponse: MutableLiveData<StatefulResult<LiveEvent<FollowProfileActionResponse>>> = MutableLiveData()
    val followActionResponse: LiveData<StatefulResult<LiveEvent<FollowProfileActionResponse>>> get() = _followActionResponse

    fun followClub(clubId: String,follow : Boolean, context: Context) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandlerWithLiveEvent(_followClubResponse) {
                        repository.followClub(clubId, follow)
                    }.handleResponse(
                        context
                    )
                gg.turnip.streamer.utils.Log.d("follow club response", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : follow club")

            }
        }
    }

    fun followAction(profileId: String, accept: Boolean) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandlerWithLiveEvent(_followActionResponse) {
                        repository.followAction(FollowActionRequest(accept,profileId))
                    }.handleResponse(
                        context
                    )
                gg.turnip.streamer.utils.Log.d("follow club response", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : follow club")

            }
        }
    }

    fun addBesties(addBestieRequest: AddBestiesRequestBody, context: Context) {
        scope.launch(ApiConstant.context) {
            StatefulResponseHandler(_addBestieResponse) {
                repository.addBesties(addBestieRequest)
            }.handleResponse(context)
        }
    }

    companion object {
        const val TAG = "RoomSharedViewModel"
    }

}