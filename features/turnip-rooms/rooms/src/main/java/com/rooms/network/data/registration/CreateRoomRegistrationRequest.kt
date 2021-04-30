package com.rooms.network.data.registration

import androidx.annotation.Keep
import com.rooms.network.data.roomdetails.RegistrationTemplate

@Keep
data class CreateRoomRegistrationRequest(val data: CreateRoomRegistration)
@Keep
data class CreateRoomRegistration(
    val limitedInventory: Boolean?,
    val totalInventory: Int?,
    val price: Int?,
    val registrationRequired: Boolean,
    val registrationTemplate: RegistrationTemplate?
)