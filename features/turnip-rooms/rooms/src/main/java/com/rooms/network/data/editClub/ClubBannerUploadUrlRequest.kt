package com.rooms.network.data.editClub

import androidx.annotation.Keep

@Keep
data class ClubBannerUploadUrlRequest(val mimeType : String, val size : Long, val reason : String,val clubId :String)
