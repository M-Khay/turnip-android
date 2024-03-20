package com.example.turnip_media_creator.network.data

import androidx.annotation.Keep

@Keep
data class ValidateCoverRequest(val data : ValidateCoverRequestBody)

@Keep
data class ValidateCoverRequestBody(val coverId :String)


@Keep
data class ValidateCoverResponse(val data : ValidateCoverData)

@Keep
data class ValidateCoverData(val canCreateZap : Boolean, val requiresPayment : Boolean)