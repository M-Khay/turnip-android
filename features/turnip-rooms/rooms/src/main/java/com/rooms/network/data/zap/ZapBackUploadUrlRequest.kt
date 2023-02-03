package com.rooms.network.data.zap

import androidx.annotation.Keep

@Keep
data class ZapBackUploadUrlRequest(val mimeType : String, val size : Long, val reason : String, val clubId: String)
