package com.rooms.network.data.clubdetail

import androidx.annotation.Keep
import com.google.gson.JsonObject

@Keep
data class FollowProfileResponse(val data : FollowProfileData)

@Keep
data class FollowProfileData(val state : String, val message :String, val analytics : JsonObject?, val followedProfileIds : List<String>)

