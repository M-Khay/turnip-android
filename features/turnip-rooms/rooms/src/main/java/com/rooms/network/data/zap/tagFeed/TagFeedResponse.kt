package com.rooms.network.data.zap.tagFeed

import androidx.annotation.Keep
import com.rooms.network.data.zap.ZapFeedChainItem

@Keep
data class TagFeedResponse(val data: TagFeedResponseBody)

@Keep
data class TagFeedResponseBody(
    val rows: MutableList<ZapFeedChainItem>?,
    val nextToken: String?
)