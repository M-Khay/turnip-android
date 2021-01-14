package com.rooms.ui.main

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.rooms.network.data.pusher.RoomPusherEvent
import com.rooms.util.Constants.ROOM_SUBSCRIBE_CHANNEL
import gg.turnip.realtime.*
import gg.turnip.streamer.utils.Prefs

class RoomSharedViewModel(val context: Application) : AndroidViewModel(context) {

    private var realTimeApi = TurnipRealTimeApiImpl()
    private var subscribedChannels = mutableListOf<String>()
    var pusherRoomEvent :MutableLiveData<RoomPusherEvent?> = MutableLiveData(null)
    private val gson = Gson()

    init {
        realTimeApi.connect()
    }

    fun subscribeToRoomEvents(channelList: List<String>?) {
        val channelToSubscribe = channelsToSubscribe(channelList)
        if (channelToSubscribe.isNotEmpty()) {
            subscribedChannels.addAll(channelToSubscribe)
            val eventsList = listOf(EventType.JOIN_ROOM, EventType.LEAVE_ROOM, EventType.EMPTY_ROOM, EventType.KICK_ROOM, EventType.MUTE_ROOM)
            channelToSubscribe.forEach {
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

    fun saveSubscribeChannels(channelList: List<String>?) {
        Prefs.putString(ROOM_SUBSCRIBE_CHANNEL,channelList.toString())
    }

    private fun roomSavedSubscribeChannel() : List<String> {
        try {
            val list = Prefs.getString(ROOM_SUBSCRIBE_CHANNEL,"[]")
            return Gson().fromJson(list,
                object :
                    TypeToken<List<String>>() {}.type
            )
        } catch (e : Exception) {
            Log.e(TAG, "roomSavedSubscribeChannel: ${e.localizedMessage}", e)
        }
        return emptyList()
    }

    fun subscribeToSavedRoomChannels() {
        subscribeToRoomEvents(roomSavedSubscribeChannel())
    }

    private fun channelsToSubscribe(channelList: List<String>?): List<String> {
        if (channelList.isNullOrEmpty()) {
            return emptyList()
        }
        if (subscribedChannels.isNullOrEmpty()) {
            return channelList
        }
        val channelsToSubscribe = mutableListOf<String>()
        channelList.forEach {
            if(!subscribedChannels.contains(it)) {
                channelsToSubscribe.add(it)
            }
        }
        return channelsToSubscribe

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