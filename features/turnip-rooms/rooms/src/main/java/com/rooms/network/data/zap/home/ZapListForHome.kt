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
    val rows: MutableList<ZapFeedChainItem>?,
    val nextToken: String?,
    val feedId: String?,
    val recommendationProfileListIndex: Int? = null
)

@Keep
data class ZapFeedChainItem(val zaps: List<ZapDetails>, val score: Int, val chainId: String, val chainHeader: ChainHeader?,
                            var showUndoRemovingRecommendedZapView: Boolean? = false, val name : String?,
                            val maxClickCount : Int = 0, val maxImpressionCount : Int = 0, val cards : List<Any> = emptyList(), val widgetType : String?
) :
    BaseFeedObject()

@Keep
@Entity(tableName = "explore_zap_list_table")
data class ZapListForExplore(
    @PrimaryKey(autoGenerate = true)
    val id: Int,
    val data: ZapListForHomeBody
)

@Keep
enum class WidgetType(val type : String) {
    USER_INTEREST_TOPIC("userTopicFirst"),
    FOLLOW_RECOMMENDATION("followRecommendation"),
    BANNER("banner"),
    USER_TOPIC("userTopicSecond"),
    CAROUSEL("carousel"),

}

