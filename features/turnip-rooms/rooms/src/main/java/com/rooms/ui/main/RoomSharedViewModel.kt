package com.rooms.ui.main

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.google.gson.Gson
import com.rooms.network.data.pusher.RoomPusherEvent
import gg.turnip.realtime.*
import java.lang.Exception

class RoomSharedViewModel(val context: Application) : AndroidViewModel(context) {

    private var realTimeApi = TurnipRealTimeApiImpl()
    private var isSubscribedToEvents = false
    var pusherRoomEvent :MutableLiveData<RoomPusherEvent?> = MutableLiveData(null)
    private val gson = Gson()

    init {
        realTimeApi.connect()
    }

    fun subscribeToRoomEvents(channelList: List<String>?) {
        if (channelList != null &&!isSubscribedToEvents) {
            isSubscribedToEvents = true
            val eventsList = listOf(EventType.JOIN_ROOM, EventType.LEAVE_ROOM, EventType.EMPTY_ROOM)
            channelList.forEach {
                val subscribe = Subscribe(it, eventsList)
                realTimeApi.subscribe(subscribe, object : TurnipRealTimeEventListener {
                    override fun onEvent(
                        channelType: ChannelType,
                        eventType: EventType,
                        data: String
                    ) {
                        onPusherEvent(channelType,eventType,data)
                    }
                })
            }
        }
    }

    private fun onPusherEvent(channelType: ChannelType, eventType: EventType, data: String) {
        Log.d(TAG, "onPusherEvent:: channelType $channelType eventType: $eventType data: $data")
        try {
            val roomData = gson.fromJson<RoomPusherEvent>(data,RoomPusherEvent::class.java)
            pusherRoomEvent.postValue(roomData)
        } catch (e : Exception) {
            Log.e(TAG, "onPusherEvent: ${e.localizedMessage}", e)
        }
    }

    companion object {
        const val TAG = "RoomSharedViewModel"
    }

}