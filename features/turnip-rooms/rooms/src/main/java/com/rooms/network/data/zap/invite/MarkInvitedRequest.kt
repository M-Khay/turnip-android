package com.rooms.network.data.zap.invite

import androidx.annotation.Keep

@Keep
data class MarkInvitedRequest (val inviteStatus:String,val phoneNumber:String)