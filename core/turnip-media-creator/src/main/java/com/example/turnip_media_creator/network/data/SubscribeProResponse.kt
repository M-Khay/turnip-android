package com.example.turnip_media_creator.network.data

import androidx.annotation.Keep
import com.google.gson.JsonObject
import gg.turnip.auth.network.data.MyClubInfo

@Keep
data class SubscribeProResponse(val data : SubscribeProData)

@Keep
data class SubscribeProData(val clubs : List<MyClubInfo>)


@Keep
data class SubscribeProRequest(val data : JsonObject)