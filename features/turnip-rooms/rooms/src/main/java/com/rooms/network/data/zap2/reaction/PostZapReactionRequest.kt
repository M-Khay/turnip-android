package com.rooms.network.data.zap2.reaction

import androidx.annotation.Keep

@Keep
data class PostZapReactionRequest (val data : ZapReactionRequest)

@Keep
data class ZapReactionRequest(val reactionId: String)
