package com.rooms.network.remote.data

data class CreateNewClubRequest(val data  : CreateNewClub)

data class CreateNewClub(val type : String,
val name: String,
val thumbnailType :String,
val thumbnailUrl : String)