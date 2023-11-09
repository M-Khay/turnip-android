package com.rooms.network.data.zap


import androidx.annotation.Keep
import com.rooms.network.data.zap.data.ChainHeader

@Keep
data class ZapListForHome(val data: ZapListForHomeBody)

@Keep
data class ZapListForHomeBody(val zapChains: MutableList<ZapFeedChainItem>?, val nextToken:String?, val feedId:String?, val recommendationProfileListIndex:Int? = null)

data class ZapFeedChainItem(val zaps : List<ZapDetails>, val score : Int, val chainId : String, val chainHeader: ChainHeader?, var showUndoRemovingRecommendedZapView: Boolean? = false) : BaseFeedObject()
