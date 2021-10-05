package gg.turnip.streamer.network.data

data class ClientRTMPUpdate(
    val name: String,
    val app: String = "live",
    val call: String = "update_publish"
)

data class ClientRTMPPublish(
    val name: String
)

data class ClientRTMPPublishDone(
    val name: String
)