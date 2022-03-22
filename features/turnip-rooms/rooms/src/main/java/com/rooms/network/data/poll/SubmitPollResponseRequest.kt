package com.rooms.network.data.poll

import androidx.annotation.Keep

@Keep
data class SubmitPollResponseRequest(val data : PollResponse)

@Keep
data class PollResponse(val pollId : String, val optionId : String)