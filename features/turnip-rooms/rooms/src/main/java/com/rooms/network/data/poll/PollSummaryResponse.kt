package com.rooms.network.data.poll

import androidx.annotation.Keep

@Keep
data class PollSummaryResponse(val data: PollSummary)

@Keep
data class PollSummary(val _id : String, val club : String, val createdAt : String,
                       val responseCount : Int, val room : String, val state : String,
                       val title : String, val updatedAt : String, val userName : String,
                       val profilePic :String, val options : List<PollOptionData>)


@Keep
data class PollOptionData(val _id : String, val count : Int, val text : String, val userList : List<PollUserData>)

@Keep
data class PollUserData(val user : String, val name : String, val profilePic : String)