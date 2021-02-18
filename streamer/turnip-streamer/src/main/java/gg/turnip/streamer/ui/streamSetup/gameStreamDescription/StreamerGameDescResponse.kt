package gg.turnip.streamer.ui.streamSetup.gameStreamDescription

data class StreamerGameDescResponse(
    val data: Data
)

data class Data(
    val title: String,
    val description: String,
    val thumbnailImageUrl : String,
    val lastUsedTitle: String?,
    val lastUsedDescription:String?
)

