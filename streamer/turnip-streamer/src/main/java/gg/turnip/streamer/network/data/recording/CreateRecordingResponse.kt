package gg.turnip.streamer.network.data.recording

import androidx.annotation.Keep
import gg.turnip.streamer.network.data.Audio
import gg.turnip.streamer.network.data.Device
import gg.turnip.streamer.network.data.Screen
import gg.turnip.streamer.network.data.Video

@Keep
data class CreateRecordingResponse(val data: Data)

@Keep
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
