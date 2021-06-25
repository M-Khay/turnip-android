package gg.turnip.streamer.network.data

import androidx.annotation.Keep

@Keep
data class CustomRTMPRequestBody(val rtmpUrl : String, val streamkey : String)