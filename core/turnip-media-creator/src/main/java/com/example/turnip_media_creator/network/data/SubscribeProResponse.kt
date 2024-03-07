package com.example.turnip_media_creator.network.data

import androidx.annotation.Keep
import com.google.gson.JsonObject

@Keep
data class SubscribeProResponse(val data : Any)

@Keep
data class SubscribeProData(val data : String)


@Keep
data class SubscribeProRequest(val data : JsonObject)