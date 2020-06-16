package gg.turnip.realtime

interface TurnipRealTimeApi {
    fun connect()
    fun subscribe(subscribe: Subscribe, eventListener: TurnipRealTimeEventListener)
}

interface TurnipRealTimeEventListener {
    fun onEvent(channelType: ChannelType, eventType: EventType, data: String)
}

data class Subscribe(val channelType: ChannelType, val eventList: List<EventType>)

enum class EventType(val eventName: String) {
    DEFAULT("default_event"),
    CHAT("chat"),
    DONATION("donation"),
    SUBSCRIPTION("subscription"),
    STATS("stats")
}

enum class ChannelType(val channelName: String) {
    DEFAULT("default"),
    YOUTUBE("youtube"),
    FACEBOOK("facebook")
}