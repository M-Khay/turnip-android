package com.rooms.network.data.clubsettings

import androidx.annotation.Keep
import gg.turnip.auth.network.data.Institute

@Keep
data class UpdateClubInfoRequest(val data : UpdateClubRequestBody)

@Keep
data class UpdateClubRequestBody(
    val type: String,
    val name: String? = null,
    val thumbnailUrl: String? = null,
    val private: Boolean? = null,
    val birthDate: Long? = null,
    val graduationStatus: String? = null,
    val institute: Institute? = null,
    val details : ClubDescription? = null
)

@Keep
data class UpdateGenderRequest(val data : UpdateGenderRequestBody)

@Keep
data class UpdateGenderRequestBody(val gender : String, val type: String)


@Keep
data class ClubDescription(var description: String?)