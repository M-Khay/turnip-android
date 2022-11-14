package com.rooms.network.data.profile

import androidx.annotation.Keep

@Keep
data class Profile(val _id :String,val profileId:String, val username:String,val name:String,val thumbnailUrl:String)
