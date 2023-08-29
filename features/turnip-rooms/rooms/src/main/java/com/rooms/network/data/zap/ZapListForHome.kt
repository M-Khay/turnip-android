package com.rooms.network.data.zap


import androidx.annotation.Keep

@Keep
data class ZapListForHome(val data: ZapListForHomeBody)

@Keep
data class ZapListForHomeBody(val zaps: MutableList<List<ZapDetails>>?, val nextToken:String?, val feedId:String?, val recommendationProfileListIndex:Int? = null)
