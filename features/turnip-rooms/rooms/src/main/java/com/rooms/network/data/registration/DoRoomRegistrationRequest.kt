package com.rooms.network.data.registration

import androidx.annotation.Keep

@Keep
data class DoRoomRegistrationRequest(val itemId: String,val additionalDetails: UserRegistrationDetails?)

@Keep
data class UserRegistrationDetails(val userInputs: List<RegistrationFields>)

@Keep
data class RegistrationFields(val name:String?, val value:String)