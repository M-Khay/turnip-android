package com.rooms.network.data.editroom

import androidx.annotation.Keep

@Keep
data class RoomBannerUploadUrlRequest(val mimeType : String, val size : Long, val reason : String, val roomId: String)
