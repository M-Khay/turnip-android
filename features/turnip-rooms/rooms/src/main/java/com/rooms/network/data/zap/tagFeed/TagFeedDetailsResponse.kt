package com.rooms.network.data.zap.tagFeed

import androidx.annotation.Keep

@Keep
data class TagFeedDetailsResponse(val data: TagFeedDetailsResponseBody)

@Keep
data class TagFeedDetailsResponseBody(
    val name: String,
    val imageUrl: String,
    val subText: String,
    val memberCount: Int,
    val memberText: String,
    val zapText: String,
    val zapCount:Int,
    val profileText: String,
    val profileImages: List<String>
)

