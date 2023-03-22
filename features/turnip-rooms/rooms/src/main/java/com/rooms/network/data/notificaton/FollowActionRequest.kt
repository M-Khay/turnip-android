package com.rooms.network.data.notificaton

import androidx.annotation.Keep


@Keep
data class FollowActionRequest(val accept : Boolean, val followerProfileId : String)
