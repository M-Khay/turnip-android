package com.rooms.network.data.zap.data

import com.google.errorprone.annotations.Keep
import com.rooms.network.data.zap.BaseFeedObject
import com.rooms.network.data.zap.ZapDetails

@Keep
data class ZapChainObjects(val zaps : List<ZapDetails>) : BaseFeedObject()