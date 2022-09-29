package com.rooms.network.data.zap


import androidx.annotation.Keep
import com.rooms.network.data.zap2.ZapDetails

@Keep
data class ZapListForHome(val data: AllZapsForClub)

@Keep
data class AllZapsForClub(val zaps: List<ZapDetails>, val nextToken:String, val feedId:String)
