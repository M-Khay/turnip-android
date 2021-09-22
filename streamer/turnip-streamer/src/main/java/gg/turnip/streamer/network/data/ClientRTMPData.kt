package gg.turnip.streamer.network.data

data class ClientRTMPUpdate(
    val streamName: String,
    val app: String = "live",
    val call: String = "update_publish"
)

data class ClientRTMPPublish(
    val streamName: String
)

data class ClientRTMPPublishDone(
    val streamName: String
)