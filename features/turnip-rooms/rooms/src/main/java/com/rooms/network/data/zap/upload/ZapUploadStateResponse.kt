package com.rooms.network.data.zap.upload

import androidx.annotation.Keep

@Keep
data class ZapUploadStateResponse(val data : UploadStateData)

@Keep
data class UploadStateData(val _id : String, val state : String)
