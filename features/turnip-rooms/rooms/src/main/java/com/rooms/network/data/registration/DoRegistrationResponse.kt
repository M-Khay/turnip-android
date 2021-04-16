package com.rooms.network.data.registration

import androidx.annotation.Keep

@Keep
data class DoRegistrationResponse(val data : RegistrationResponseData)

@Keep
data class RegistrationResponseData(val type : String,val isComplete : Boolean, val order : RegistrationOrder)

@Keep
data class RegistrationOrder(val _id : String,val price : Int,val commission : Int, val state : String, val userId : String,val createdAt : String,val updatedAt : String)