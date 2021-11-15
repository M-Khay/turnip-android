package gg.turnip.streamer.network.data

import gg.turnip.streamer.ui.streamSetup.gameSelect.SocialInfo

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
    val widgets: List<Widget>?,
    val device: Device,
    val os: Os,
    val screen: Screen,
    val app: App,
    val game: String,
    val infobar:InfoBar,
    val overlayUrl: String?,
    val thumbnailUrl: String?,
    val delayInSeconds: Int,
    val customOverlay: Boolean?,
    val orientation : String,
    val watchParty : Boolean? = true
)

data class InfoBar(val infobarId: String?, val socialInfo: SocialInfo?)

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

data class Device(
    val id: String,
    val manufacturer: String,
    val model: String,
    val name: String,
    val type: String
)

data class Os(
    val name: String,
    val version: String
)

data class Screen(
    val density: Double,
    val height: Int,
    val width: Int
)

data class App(
    val build: String,
    val name: String,
    val namespace: String, //package
    val version: String
)

data class Config(val imageUrl: String?)