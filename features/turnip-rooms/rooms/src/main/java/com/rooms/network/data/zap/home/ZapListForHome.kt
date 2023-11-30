package com.rooms.network.data.zap


import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.rooms.network.data.zap.data.ChainHeader

@Keep
@Entity(tableName = "friends_zap_list_table")
data class ZapListForHome(
    @PrimaryKey(autoGenerate = true)
    val id: Int,
    val data: ZapListForHomeBody
)

@Keep
data class ZapListForHomeBody(
    val zapChains: MutableList<ZapFeedChainItem>?,
    val nextToken: String?,
    val feedId: String?,
    val recommendationProfileListIndex: Int? = null
)

@Keep
data class ZapFeedChainItem(val zaps: List<ZapDetails>, val score: Int, val chainId: String, val chainHeader: ChainHeader?, var showUndoRemovingRecommendedZapView: Boolean? = false) :
    BaseFeedObject()

@Keep
@Entity(tableName = "explore_zap_list_table")
data class ZapListForExplore(
    @PrimaryKey(autoGenerate = true)
    val id: Int,
    val data: ZapListForHomeBody
)

