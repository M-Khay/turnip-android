package com.rooms.network.data.zap

import androidx.annotation.Keep
import com.rooms.network.data.zap2.ZapDetails
@Keep
data class AllZapBackListResponse(val data : AllZapBackListResponseBody)
@Keep
data class AllZapBackListResponseBody(val zaps : AllZapBackListResponseBodyDetails)
@Keep
data class AllZapBackListResponseBodyDetails(val parentZap : ZapDetails, val zaps: List<ZapDetails>)
