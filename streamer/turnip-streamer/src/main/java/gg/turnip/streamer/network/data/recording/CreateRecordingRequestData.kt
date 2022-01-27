package gg.turnip.streamer.network.data.recording

import androidx.annotation.Keep
import gg.turnip.streamer.network.data.*

@Keep
data class CreateRecordingRequest(val data: CreateRecordingRequestData)

@Keep
data class CreateRecordingRequestData(
    val video: Video,
    val audio: Audio,
    val app: App,
    val device: Device,
    val os: Os,
    val screen: Screen
)