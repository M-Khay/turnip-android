package com.rooms.ui.main

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.rooms.appState.PusherEventListener
import com.rooms.network.data.pusher.RoomPusherEvent
import com.rooms.util.LiveEvent
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.disposables.Disposable

class RoomSharedViewModel(val context: Application) : AndroidViewModel(context) {


    var pusherRoomEvent :MutableLiveData<LiveEvent<RoomPusherEvent>> = MutableLiveData(LiveEvent(
        RoomPusherEvent("","",0,null)
    ))
    private var roomEventDisposable : Disposable


    init {
        Log.d(TAG, "RoomSharedViewModel : created ")
        roomEventDisposable  = PusherEventListener.getPusherEventObservable()
            .observeOn(AndroidSchedulers.mainThread()).subscribe {
            pusherRoomEvent.postValue(LiveEvent(it))
        }
    }

    fun subscribeToRoomEvents(channelList: List<String>?) {
        PusherEventListener.subscribeToRoomEvents(channelList)
    }

    fun saveSubscribeChannels(channelList: List<String>?) {
        PusherEventListener.saveSubscribeChannels(channelList)
    }

    fun subscribeToSavedRoomChannels() {
        PusherEventListener.subscribeToSavedRoomChannels()
    }

    override fun onCleared() {
        super.onCleared()
        roomEventDisposable.dispose()
    }

    companion object {
        const val TAG = "RoomSharedViewModel"
    }

}