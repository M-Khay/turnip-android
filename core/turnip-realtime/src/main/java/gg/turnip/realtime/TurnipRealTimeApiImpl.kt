package gg.turnip.realtime

import gg.turnip.realtime.pusher.PusherListener
import gg.turnip.realtime.pusher.PusherManager

class TurnipRealTimeApiImpl : TurnipRealTimeApi {
    var pusherManager: PusherManager? = null

    override fun connect() {
        pusherManager = PusherManager()
    }

    private fun getChannelType(channelName: String): ChannelType =
        when (channelName) {
            ChannelType.CHAT.channelName -> ChannelType.CHAT
            else -> ChannelType.DEFAULT
        }

    private fun getEventType(eventName: String): EventType = when (eventName) {
        EventType.YOUTUBE.eventName -> EventType.YOUTUBE
        else -> EventType.DEFAULT
    }

    override fun subscribe(subscribe: Subscribe, eventListener: TurnipRealTimeEventListener) {
        pusherManager?.subscribe(
            subscribe.channelType,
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
}