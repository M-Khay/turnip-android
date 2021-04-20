package com.rooms.network.data.registration


data class DoRoomRegistrationRequest(val itemId: String,val additionalDetails: UserRegistrationDetails?)

data class UserRegistrationDetails(val userInputs: List<RegistrationFields>)

data class RegistrationFields(val name:String?, val value:String)