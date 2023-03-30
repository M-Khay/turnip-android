package com.rooms.network.data.clubsettings

import androidx.annotation.Keep
import com.rooms.network.data.clubdetail.Details

@Keep
data class UpdateClubInfoRequest(val data : UpdateClubRequestBody)

@Keep
data class UpdateClubRequestBody(val type : String, val name : String, val thumbnailUrl : String?, val private : Boolean?, val details : ClubDescription?)

@Keep
data class ClubDescription(var description: String?)