package com.rooms.network.data.notificaton

import com.google.errorprone.annotations.Keep

@Keep
data class FollowActionRequest(val accept : Boolean, val followerProfileId : String)
