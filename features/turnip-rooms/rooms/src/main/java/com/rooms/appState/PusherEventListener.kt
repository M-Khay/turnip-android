package com.rooms.appState

import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.rooms.network.data.pusher.RoomPusherEvent
import com.rooms.util.Constants
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.*
import gg.turnip.streamer.utils.Prefs
import io.reactivex.rxjava3.subjects.PublishSubject

object PusherEventListener {

    private val realTimeApi = TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
    private var subscribedChannels = mutableListOf<String>()
    private val gson = Gson()

    private val roomPusherEvent =  PublishSubject.create<RoomPusherEvent>()

    init {
        realTimeApi?.connect()
    }

    fun getPusherEventObservable(): PublishSubject<RoomPusherEvent> = roomPusherEvent

    fun subscribeToRoomEvents(channelList: Set<String>) {
        val channelToSubscribe = channelsToSubscribe(channelList)
        if (channelToSubscribe.isNotEmpty()) {
            subscribedChannels.addAll(channelToSubscribe)
            val eventsList = listOf(EventType.JOIN_ROOM, EventType.LEAVE_ROOM, EventType.EMPTY_ROOM, EventType.KICK_ROOM, EventType.MUTE_ROOM,
                EventType.CLUB_ROLE_CHANGE,EventType.UPDATE_PUBLISHER,EventType.SWITCH_TO_AUDIENCE,EventType.SWITCH_TO_HOST,EventType.ROOM_UPDATE_MEMBERS,
                EventType.ROOM_UPDATE
            )
            channelToSubscribe.forEach {
                Log.d(TAG, "subscribedToRoomEvents: channel $it")
                val subscribe = Subscribe(it, eventsList)
                realTimeApi?.subscribe(subscribe, object : TurnipRealTimeEventListener {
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
            roomPusherEvent.onNext(roomData)
        } catch (e : Exception) {
            Log.e(TAG, "onPusherEvent: ${e.localizedMessage}", e)
        }
    }

    private fun channelsToSubscribe(channelList: Set<String>?): Set<String> {
        if (channelList.isNullOrEmpty()) {
            return emptySet()
        }
        if (subscribedChannels.isNullOrEmpty()) {
            return channelList
        }
        val channelsToSubscribe = mutableSetOf<String>()
        channelList.forEach {
            if(!subscribedChannels.contains(it)) {
                channelsToSubscribe.add(it)
            }
        }
        return channelsToSubscribe
    }

    fun subscribeToRoomEvent( channel : String) {
        val subscribe = Subscribe(channel, roomEventList)
        realTimeApi?.subscribe(subscribe, object : TurnipRealTimeEventListener {
            override fun onEvent(
                channelType: ChannelType,
                eventType: EventType,
                data: String
            ) {
                onPusherEvent(channelType,eventType,data)
            }
        })
        Log.d(TAG, "subscribeToRoomEvent: channel $channel")
    }

    fun unSubscribeToRoomEvent( channel : String) {
        realTimeApi?.unSubscribe(channel)
        Log.d(TAG, "unSubscribeToRoomEvent: channel $channel")
    }

    const val TAG = "PusherEventListener"

    val roomEventList = listOf(EventType.JOIN_ROOM, EventType.LEAVE_ROOM, EventType.EMPTY_ROOM,
        EventType.KICK_ROOM, EventType.MUTE_ROOM,
        EventType.CLUB_ROLE_CHANGE,EventType.UPDATE_PUBLISHER,
        EventType.SWITCH_TO_AUDIENCE,EventType.SWITCH_TO_HOST,
        EventType.ROOM_UPDATE_MEMBERS,
        EventType.ROOM_UPDATE
    )

}