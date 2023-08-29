package com.rooms.network.data.zap

import androidx.annotation.Keep

@Keep
data class AllZapBackListResponse(val data : AllZapBackListResponseBody)
@Keep
data class AllZapBackListResponseBody(val rootZapChain : List<ZapDetails>, val subChains : List<List<ZapDetails>>)
