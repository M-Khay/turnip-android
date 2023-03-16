package com.rooms.network.data.clubsettings

import androidx.annotation.Keep

@Keep
data class UpdateClubInfoRequest(val data : UpdateClubRequestBody)

@Keep
data class UpdateClubRequestBody(val type : String, val name : String, val thumbnailUrl : String?, val private : Boolean?)