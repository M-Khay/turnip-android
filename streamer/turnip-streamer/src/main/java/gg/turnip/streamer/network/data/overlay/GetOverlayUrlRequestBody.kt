package gg.turnip.streamer.network.data.overlay

import androidx.annotation.Keep

@Keep
data class GetOverlayUrlRequestBody(val mimeType : String, val size : Long, val reason : String)