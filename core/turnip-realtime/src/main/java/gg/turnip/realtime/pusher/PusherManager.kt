package gg.turnip.realtime.pusher

import com.pusher.client.Pusher

import com.pusher.client.PusherOptions
import com.pusher.client.channel.Channel
import gg.turnip.realtime.ChannelType
import gg.turnip.realtime.EventType
import gg.turnip.realtime.TurnipRealTimeEventListener


class PusherManager {
    private val channelMap = mutableMapOf<String, Channel>()
    private var pusher: Pusher
    init {
        val options = PusherOptions()
        options.setCluster(PusherConstants.APP_CLUSTER)

        pusher = Pusher(PusherConstants.APP_KEY, options)
        pusher.connect()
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
}

interface PusherListener {
    fun onEvent(channelName: String, eventName: String, data: String)
}