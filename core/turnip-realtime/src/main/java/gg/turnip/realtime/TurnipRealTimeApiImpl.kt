package gg.turnip.realtime

import android.content.Context
import com.google.firebase.database.ValueEventListener
import gg.turnip.realtime.firebaseDatabase.RealtimeDatabaseManager
import gg.turnip.realtime.pusher.PusherListener
import gg.turnip.realtime.pusher.PusherManager

class TurnipRealTimeApiImpl : TurnipRealTimeApi {

    var pusherManager: PusherManager? = null
    private val firebaseDatabaseManager = RealtimeDatabaseManager()

    override fun connect() {
        if (pusherManager == null) {
            pusherManager = PusherManager()
        }
    }

    private fun getChannelType(channelName: String): ChannelType =
        when (channelName) {
            ChannelType.YOUTUBE.channelName -> ChannelType.YOUTUBE
            else -> ChannelType.DEFAULT
        }

    private fun getEventType(eventName: String): EventType = when (eventName) {
        EventType.CHAT.eventName -> EventType.CHAT
        EventType.DONATION.eventName -> EventType.DONATION
        EventType.SUBSCRIPTION.eventName -> EventType.SUBSCRIPTION
        EventType.STATS.eventName -> EventType.STATS
        EventType.RECONNECT.eventName -> EventType.RECONNECT
        else -> EventType.DEFAULT
    }

    override fun subscribe(subscribe: Subscribe, eventListener: TurnipRealTimeEventListener) {
        pusherManager?.subscribe(
            subscribe.channelId,
            subscribe.eventList,
            object : PusherListener {
                override fun onEvent(channelName: String, eventName: String, data: String) {
                    eventListener.onEvent(
                        getChannelType(channelName),
                        getEventType(eventName),
                        data
                    )
                }
            })
    }

    override fun unSubscribe(channelId: String) {
        pusherManager?.unSubscribe(channelId)
    }

    override fun connectIfNotConnected() {
        pusherManager?.reconnectIfNotConnected()
    }

    override fun subscribeToAudioRoom(
        context: Context,
        channelKey: String?,
        valueEventListener: ValueEventListener
    ) {
        firebaseDatabaseManager.subscribeToAudioRoom(context, channelKey, valueEventListener)
    }

    override fun unsubscribeToAudioRoom(
        context: Context,
        channelKey: String?,
        valueEventListener: ValueEventListener
    ) {
        firebaseDatabaseManager.unsubscribeToAudioRoom(context, channelKey, valueEventListener)
    }
}