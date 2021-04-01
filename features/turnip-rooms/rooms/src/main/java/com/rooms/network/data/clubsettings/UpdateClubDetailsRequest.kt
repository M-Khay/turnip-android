package com.rooms.network.data.clubsettings

import androidx.annotation.Keep

@Keep
data class UpdateClubDetailsRequest(val data : UpdateClubRoleBody)

@Keep
data class UpdateClubRoleBody(val role : String)