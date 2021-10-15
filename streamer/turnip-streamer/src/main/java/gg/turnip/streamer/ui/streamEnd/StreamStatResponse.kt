package gg.turnip.streamer.ui.streamEnd

import androidx.annotation.Keep

@Keep
data class StreamStatResponse(val data : StreamStats)

@Keep
data class StreamStats(val streamDuration : Long, val streamStats : StreamInfo?)

@Keep
data class StreamInfo(val views : Int)