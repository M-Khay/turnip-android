package com.rooms.network.data.registration

import com.rooms.network.data.roomdetails.RegistrationTemplate

data class CreateRoomRegistrationRequest(val data: CreateRoomRegistration)
data class CreateRoomRegistration(
    val limitedInventory: Boolean?,
    val totalInventory: Int?,
    val price: Int?,
    val registrationRequired: Boolean,
    val registrationTemplate: RegistrationTemplate?
)