package gg.turnip.streamer.network.data

import androidx.annotation.Keep

@Keep
data class UpdateUserRequest(val firstName : String,val lastName: String, val profilePicUrl: String?)