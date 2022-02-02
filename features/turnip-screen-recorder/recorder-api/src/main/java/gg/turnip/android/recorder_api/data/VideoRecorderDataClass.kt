package gg.turnip.android.recorder_api.data

import android.media.MediaCodec
import android.media.MediaFormat
import java.nio.ByteBuffer

data class RecorderData(
    val byteBuffer: ByteBuffer,
    val info: MediaCodec.BufferInfo,
    val trackType: TrackType
)

data class TrackData(val trackType: TrackType, val format: MediaFormat)
enum class TrackType(val type: Int) {
    VIDEO(0),
    AUDIO(1)
}
