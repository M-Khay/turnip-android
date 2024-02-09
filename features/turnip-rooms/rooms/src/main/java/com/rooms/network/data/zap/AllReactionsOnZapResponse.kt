package com.rooms.network.data.zap

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize

@Keep
data class AllReactionsOnZapResponse(val data: List<UsersZapReaction>)

@Parcelize
@Keep
data class UsersZapReaction(
    val _id: String,
    val userId: String,
    val profilePic: String,
    val reactionId: String,
    val updatedAt: String,
    val username: String,
    val profileId: String,
    var reactionUrl: String? = null
) : Parcelable
