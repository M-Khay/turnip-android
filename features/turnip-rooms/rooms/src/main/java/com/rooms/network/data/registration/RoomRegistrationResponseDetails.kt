package com.rooms.network.data.registration

import androidx.annotation.Keep

@Keep
data class RoomRegistrationResponseDetails(val data : RegistrationResponse?)

@Keep
data class RegistrationResponse(val headers : List<String>? , val values : List<Array<RegistrationDetailPair>>?)

@Keep
data class RegistrationDetailPair(val name: String, val value : String)