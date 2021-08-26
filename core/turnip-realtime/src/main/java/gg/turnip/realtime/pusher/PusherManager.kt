package gg.turnip.realtime.pusher

import android.util.Log
import com.pusher.client.Pusher

import com.pusher.client.PusherOptions
import com.pusher.client.channel.Channel
import com.pusher.client.connection.ConnectionEventListener
import com.pusher.client.connection.ConnectionState
import com.pusher.client.connection.ConnectionStateChange
import gg.turnip.realtime.ChannelType
import gg.turnip.realtime.EventType
import gg.turnip.realtime.TurnipRealTimeEventListener
import java.lang.Exception


class PusherManager {
    private val channelMap = mutableMapOf<String, Channel>()
    private var pusher: Pusher
    init {
        val options = PusherOptions()
        options.setCluster(PusherConstants.APP_CLUSTER)

        pusher = Pusher(PusherConstants.APP_KEY, options)
        connectPusher()
    }

    private fun connectPusher() {
        pusher.connect(
            object : ConnectionEventListener {
                override fun onConnectionStateChange(change: ConnectionStateChange?) {
                    Log.d(
                        TAG,
                        "onConnectionStateChange: current ${change?.currentState} previous ${change?.previousState}"
                    )
                }

                override fun onError(message: String?, code: String?, e: Exception?) {
                    Log.e(TAG, "onError: $message", e)
                }
            })
    }

    fun reconnectIfNotConnected() {
        if (pusher.connection.state == ConnectionState.DISCONNECTED) {
            connectPusher()
        }
    }

    fun subscribe(channelId: String, eventList: List<EventType>, listener: PusherListener) {
        val channel = pusher.subscribe(channelId)
        eventList.forEach { event ->
            channel.bind(event.eventName) {
                listener.onEvent(it.channelName, it.eventName, it.data)
            }
        }
        channelMap[channelId] = channel
    }

    fun unSubscribe(channelId: String) {
        pusher.unsubscribe(channelId)
    }

    companion object {
        const val TAG = "PusherManager"
    }
}

interface  PusherListener {
    fun onEvent(channelName: String, eventName: String, data: String)
}