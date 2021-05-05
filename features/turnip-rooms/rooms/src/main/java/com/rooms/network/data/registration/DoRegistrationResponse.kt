package com.rooms.network.data.registration

import androidx.annotation.Keep

@Keep
data class DoRegistrationResponse(val data : RegistrationResponseData)

@Keep
data class RegistrationResponseData(val type : String,val isComplete : Boolean, val _id : String,val price : Int,val commission : Float, val state : String, val payment : OrderPayment?, val createdAt : String,val updatedAt : String, val userId : String, val razorpayOrderId : String)

@Keep
data class OrderPayment( val razorPayApiKey : String, val razorpayOrderId : String)