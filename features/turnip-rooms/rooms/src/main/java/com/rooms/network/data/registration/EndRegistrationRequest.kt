package com.rooms.network.data.registration


data class EndRegistrationRequest(val data : RegistrationStateRequest)

data class RegistrationStateRequest(val state: String)