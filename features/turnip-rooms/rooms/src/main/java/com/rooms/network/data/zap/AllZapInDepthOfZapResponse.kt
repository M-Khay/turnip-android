package com.rooms.network.data.zap

import androidx.annotation.Keep
import com.rooms.network.data.zap2.ZapDetails

@Keep
data class AllZapInDepthOfZapResponse(val data: AllZapInDepthOfZapResponseBody)

@Keep
data class AllZapInDepthOfZapResponseBody(val zaps: AllZapInDepthOfZapResponseParentBody)

@Keep
data class AllZapInDepthOfZapResponseParentBody(val zap: ZapDetails?, val parents: List<ZapDetails>?)
