package gg.turnip.streamer.network.data.recording

import gg.turnip.streamer.network.data.*

data class CreateRecordingRequest(val data: CreateRecordingRequestData)
data class CreateRecordingRequestData(
    val video: Video,
    val audio: Audio,
    val app: App,
    val device: Device,
    val os: Os,
    val screen: Screen
)