package com.rooms.network.data.editroom

import androidx.annotation.Keep

@Keep
data class UpdateRoomBannerRequest(val data : UpdateRoomBannerDetails)

@Keep
data class UpdateRoomBannerDetails(val type: String= "Room",val details: UpdateRoomBannerRequestBody)

@Keep
data class UpdateRoomBannerRequestBody(val coverImageUrl:String?)