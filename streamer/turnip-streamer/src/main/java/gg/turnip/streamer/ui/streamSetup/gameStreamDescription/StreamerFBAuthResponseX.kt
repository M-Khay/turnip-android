package gg.turnip.streamer.ui.streamSetup.gameStreamDescription

import gg.turnip.streamer.ui.streamSetup.gameSelect.StreamingAccount

data class StreamerFBAuthResponseX(
    val data: StreamerGoogleAuthResponseXData
)

data class StreamerFBAuthResponseXData(
    val __v: Int,
    val _id: String,
    val accessToken: String,
    val createdAt: String,
    val email: String,
    val emailVerified: Boolean,
    val firstName: String,
    val lastName: String,
    val profilePicUrl: String,
    val streamingAccounts: List<StreamingAccount>,
    val streamkey: String,
    val type: String,
    val updatedAt: String,
    val newUser: Boolean
)

/*
data class StreamingAccount(
    val __v: Int,
    val _id: String,
    val createdAt: String,
    val description: String,
    val platform: String,
    val resourceId: String,
    val statistics: Statistics,
    val thumbnailUrl: String,
    val title: String,
    val type: String,
    val updatedAt: String,
    val userId: String
)
*/

data class StreamerFBAuthStatistics(
    val commentCount: Int,
    val subscriberCount: Int,
    val videoCount: Int,
    val viewCount: Int
)