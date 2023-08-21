package com.rooms.network.data.zap

import androidx.annotation.Keep
import gg.turnip.auth.network.data.Institute

@Keep
data class RecommendedProfileListResponse(
    val profileList: MutableList<Profile>
)

@Keep
data class Profile(
    val institute: Institute,
    var myFollowState: String,
    val name: String,
    val `private`: Boolean,
    val profileFollowState: String,
    val profileId: String,
    val rank: Int,
    val score: Double,
    val stickerUrl: String,
    val subText: String,
    val thumbnailUrl: String,
    val type: String,
    val userId: String,
    val username: String
)

