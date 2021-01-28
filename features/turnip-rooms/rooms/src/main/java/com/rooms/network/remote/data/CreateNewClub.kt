package com.rooms.network.remote.data

import androidx.annotation.Keep

@Keep
data class CreateNewClubRequest(val data  : CreateNewClub)

@Keep
data class CreateNewClub(val type : String,
val name: String,
val thumbnailType :String,
val thumbnailUrl : String)