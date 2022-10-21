package com.rooms.network.data.clubdetail

import androidx.annotation.Keep

@Keep
data class ClubMemberResponse(val data: FollowersListItem)

@Keep
data class FollowersListItem(
    val profiles: List<FollowMember>,
    val totalDocs: Int,
    val hasNextPage: Boolean,
    val pagingCounter: Int,
    val page: Int,
    val totalPages: Int
)

@Keep
data class FollowMember(
    val _id: String,
    val name: String,
    val thumbnailUrl: String,
    val username: String
)