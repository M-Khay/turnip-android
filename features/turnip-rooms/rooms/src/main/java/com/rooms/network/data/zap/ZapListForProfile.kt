package com.rooms.network.data.zap

import androidx.annotation.Keep

@Keep
data class ZapListForProfileResponse(val data: ZapListForProfileBody)

@Keep
data class ZapListForProfileBody(val zapChains: List<ZapFeedChainItem>, val nextToken:String)
