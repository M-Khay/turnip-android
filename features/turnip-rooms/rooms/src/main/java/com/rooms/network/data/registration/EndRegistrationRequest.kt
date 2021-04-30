package com.rooms.network.data.registration

import androidx.annotation.Keep

@Keep
data class EndRegistrationRequest(val data : RegistrationStateRequest)

@Keep
data class RegistrationStateRequest(val state: String)