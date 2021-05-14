package com.rooms.network.data.registration

data class RoomRegistrationResponseDetails(val data : RegistrationResponse)

data class RegistrationResponse(val headers : List<String> , val values : List<Array<RegistrationDetailPair>>)

data class RegistrationDetailPair(val name: String, val value : String)