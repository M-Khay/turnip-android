package com.rooms.network.data.notificaton

import androidx.annotation.Keep

@Keep
data class FollowRequestsResponse(val data : FollowRequests)

@Keep
data class FollowRequests(val metaData : FollowRequestMeta, val requests: List<FollowRequestItem>)

@Keep
data class FollowRequestMeta(val count : Int, val message : String, val profilePics : List<String>)

@Keep
data class FollowRequestItem(val _id : String, val deleted : Boolean, val followedProfileId : String, val followedUserId : String,
                             val followerName : String, val followerProfileId: String,
                             val followerProfilePic : String, val followerUsername : String,
                             val followerUserId : String, var myFollowState : String,
                             val updatedAt : String, var profileFollowState : String,
                             val timestamp : Long)