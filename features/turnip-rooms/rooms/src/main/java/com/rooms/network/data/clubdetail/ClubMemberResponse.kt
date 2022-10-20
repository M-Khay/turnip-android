package com.rooms.network.data.clubdetail

import androidx.annotation.Keep

@Keep
data class ClubMemberResponse(val data : FollowersListItem)

@Keep
data class FollowersListItem(val following : List<FollowMember>)

@Keep
data class FollowMember(val _id : String, val name : String, val thumbnailUrl : String, val username : String, val userId : String)