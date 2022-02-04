package com.rooms.network.data.roomChat

import androidx.annotation.Keep

@Keep
class ChatImageUploadRequest (val mimeType : String, val size : Long, val reason : String, val roomId:String, val clubId :String)
