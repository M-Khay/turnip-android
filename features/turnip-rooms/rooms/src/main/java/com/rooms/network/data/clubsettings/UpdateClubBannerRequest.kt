package com.rooms.network.data.clubsettings

import androidx.annotation.Keep
import com.rooms.network.data.editroom.UpdateRoomBannerRequestBody

@Keep
data class UpdateClubBannerRequest(val data : UpdateClubBannerDetails)

@Keep
data class UpdateClubBannerDetails(val type: String = "Club",val details: UpdateClubBannerRequestBody)

@Keep
data class UpdateClubBannerRequestBody(val coverImageUrl:String?)