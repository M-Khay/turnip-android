package com.rooms.network.data.search

import androidx.annotation.Keep

@Keep
data class FollowRecommendationResponse(val selected:Int, val expanded:Int, val profiles: List<FollowRecommendationProfile>, val count : Int?)

@Keep
data class FollowRecommendationProfile(
    val _id: String,
    val profileId: String,
    val userId: String,
    val username: String,
    val name: String,
    val thumbnailUrl: String,
    val subText: String,
    val stickerUrl: String,
    val type : String,
    var myFollowState : String,
    val private : Boolean
)
