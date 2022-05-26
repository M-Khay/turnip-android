package com.rooms.network.data.clubsettings

import androidx.annotation.Keep

@Keep
data class ClubImageUploadUrlRequest(val mimeType : String, val size : Long, val reason : String,val clubId :String)