package com.rooms.network.data.zap

import androidx.annotation.Keep
import java.io.File
import java.io.InputStream

@Keep
data class ZapReactionInfo(
    val reactionId: String, val reactionIconResource: String,
    val reactionAnimationResource: InputStream
)
