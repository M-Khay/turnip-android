package gg.turnip.streamer.network.data.overlay

import androidx.annotation.Keep

@Keep
data class GetOverlayUrlResponse(val data : UploadUrlData?)

@Keep
data class UploadUrlData(val uploadUrl : String)