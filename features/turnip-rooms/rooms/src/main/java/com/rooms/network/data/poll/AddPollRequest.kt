package com.rooms.network.data.poll

import androidx.annotation.Keep

@Keep
data class AddPollRequest(val room : String, val club : String, val title : String, val description : String, val options : List<PollOption>)

@Keep
data class PollOption(val text : String)

@Keep
data class AddPollData(val data : AddPollRequest)