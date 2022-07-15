package com.rooms.network.data.zap

import com.rooms.network.data.zap2.ZapDetails

data class AllZapBackListResponse(val data : AllZapBackListResponseBody)

data class AllZapBackListResponseBody(val zaps : AllZapBackListResponseBodyDetails)

data class AllZapBackListResponseBodyDetails(val parentZap : ZapDetails, val zaps: List<ZapDetails>)
