package gg.turnip.streamer.ui.streamSetup.gameStreamDescription

data class StreamerGameDescResponse(
    val data: Data
)

data class Data(
    val type: String,
    val attributes: Attributes
)

data class Attributes(
    val title: String,
    val description: String
)