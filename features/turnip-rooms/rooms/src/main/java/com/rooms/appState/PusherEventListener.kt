package com.rooms.appState

import android.util.Log
import com.google.gson.Gson
import com.rooms.network.data.pusher.RoomPusherEvent
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.*
import gg.turnip.streamer.ui.overlay.expanded.panel.donationOverlay.DonationEntity
import io.reactivex.rxjava3.subjects.PublishSubject

object PusherEventListener {

    private val realTimeApi = TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
    private var subscribedChannels = mutableListOf<String>()
    private val gson = Gson()

    private val roomPusherEvent = PublishSubject.create<RoomPusherEvent>()
    private val donationPusherEvent = PublishSubject.create<DonationEntity>()

    init {
        realTimeApi?.connect()
    }


    fun getRoomPusherEventObservable(): PublishSubject<RoomPusherEvent> = roomPusherEvent
    fun getDonationPusherEventObservable(): PublishSubject<DonationEntity> = donationPusherEvent

    fun subscribeToRoomEvents(channelList: Set<String>) {
        val channelToSubscribe = channelsToSubscribe(channelList)
        if (channelToSubscribe.isNotEmpty()) {
            subscribedChannels.addAll(channelToSubscribe)
            val eventsList = listOf(
                EventType.JOIN_ROOM,
                EventType.KICK_ROOM,
                EventType.MUTE_ROOM,
                EventType.CLUB_ROLE_CHANGE,
                EventType.UPDATE_PUBLISHER,
                EventType.SWITCH_TO_AUDIENCE,
                EventType.SWITCH_TO_HOST,
                //EventType.ROOM_UPDATE_MEMBERS,EventType.LEAVE_ROOM, EventType.EMPTY_ROOM,
                EventType.ROOM_UPDATE,
                EventType.DONATION,
                EventType.ROOM_TOGGLE_AUDIENCE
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
                        onPusherEvent(channelType, eventType, data)
                    }
                })
            }
        }
    }

    private fun onPusherEvent(channelType: ChannelType, eventType: EventType, data: String) {
        Log.d(TAG, "onPusherEvent:: channelType $channelType eventType: $eventType data: $data")
        when (eventType) {
            EventType.DONATION -> {
                try {
                    val donationData =
                        gson.fromJson<DonationEntity>(data, DonationEntity::class.java)
                    donationPusherEvent.onNext(donationData)
                } catch (e: Exception) {
                    Log.e(TAG, "onPusherEvent: ${e.localizedMessage}", e)
                }
            }
            // when event type is JOIN_ROOM, LEAVE_ROOM, CLUB_ROLE_CHANGE etc... go to else
            else -> {
                try {
                    val roomData = gson.fromJson<RoomPusherEvent>(data, RoomPusherEvent::class.java)
                    roomPusherEvent.onNext(roomData)
                } catch (e: Exception) {
                    Log.e(TAG, "onPusherEvent: ${e.localizedMessage}", e)
                }
            }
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
            if (!subscribedChannels.contains(it)) {
                channelsToSubscribe.add(it)
            }
        }
        return channelsToSubscribe
    }

    fun subscribeToRoomEvent(channel: String) {
        val subscribe = Subscribe(channel, roomEventList)
        realTimeApi?.subscribe(subscribe, object : TurnipRealTimeEventListener {
            override fun onEvent(
                channelType: ChannelType,
                eventType: EventType,
                data: String
            ) {
                onPusherEvent(channelType, eventType, data)
            }
        })
        Log.d(TAG, "subscribeToRoomEvent: channel $channel")
    }

    fun unSubscribeToRoomEvent(channel: String) {
        realTimeApi?.unSubscribe(channel)
        Log.d(TAG, "unSubscribeToRoomEvent: channel $channel")
    }

    const val TAG = "PusherEventListener"

    private val roomEventList = listOf(
        EventType.EMPTY_ROOM,
        EventType.KICK_ROOM,
        EventType.MUTE_ROOM,
        EventType.CLUB_ROLE_CHANGE,
        EventType.UPDATE_PUBLISHER,
        EventType.SWITCH_TO_AUDIENCE,
        EventType.SWITCH_TO_HOST,
        //EventType.ROOM_UPDATE_MEMBERS,EventType.JOIN_ROOM,EventType.LEAVE_ROOM,
        EventType.ROOM_UPDATE,
        EventType.DONATION,
        EventType.ROOM_TOGGLE_AUDIENCE,
        EventType.ROOM_TOGGLE_AUDIENCE_V2,
        EventType.SLOW_MODE

    )

}