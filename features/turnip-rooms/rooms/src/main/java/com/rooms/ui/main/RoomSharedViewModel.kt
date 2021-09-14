package com.rooms.ui.main

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.rooms.appState.PusherEventListener
import com.rooms.network.data.pusher.RoomPusherEvent
import com.rooms.util.LiveEvent
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.disposables.Disposable

class RoomSharedViewModel(val context: Application) : AndroidViewModel(context) {


    var pusherRoomEvent :MutableLiveData<LiveEvent<RoomPusherEvent>> = MutableLiveData(LiveEvent(
        RoomPusherEvent("","",0,null)
    ))
    private var roomEventDisposable : Disposable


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

    companion object {
        const val TAG = "RoomSharedViewModel"
    }

}