package gg.turnip.streamer.network.data.recording

import gg.turnip.streamer.network.data.Audio
import gg.turnip.streamer.network.data.Device
import gg.turnip.streamer.network.data.Screen
import gg.turnip.streamer.network.data.Video

data class CreateRecordingResponse(val data: Data)
data class Data(
    val type: String?,
    val _id: String?,
    val video: Video,
    val audio: Audio,
    val device: Device,
    val screen: Screen,
    val userId: String?,
    val startTime: String?,
    val createdAt: String?,
    val updatedAt: String?
)
