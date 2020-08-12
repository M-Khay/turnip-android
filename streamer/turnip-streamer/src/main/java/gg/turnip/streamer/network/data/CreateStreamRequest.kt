package gg.turnip.streamer.network.data

data class CreateStreamRequest(
    val data: CreateStreamRequestData
)


data class CreateStreamRequestData(
    val title: String,
    val description: String,
    val streamTargets: List<String>,
    val video: Video,
    val audio: Audio,
    val privacy: String,
    val widgets: List<Widget>?
)

data class Attributes(val title: String?, val description: String?)
data class Video(
    val codec: String?,
    val width: Int?,
    val height: Int?,
    val frameRate: Int?,
    val bitrate: Int?,
    val aspectRatio: String?,
    val gopSize: Int?
)

data class Audio(
    val codec: String?,
    val channels: Int?,
    val sampleRate: Int?,
    val bitPerSample: Int?
)

data class Widget(
    val type: String?,
    val name: String?,
    val id: String?,
    val x: Int,
    val y: Int,
    val w: Int,
    val h: Int,
    val config: Config
)

data class Config(val imageUrl: String?)