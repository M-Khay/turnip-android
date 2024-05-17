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
data class ZapFeedChainItem(val zaps: List<ZapDetails>?, var score: Int, val chainId: String, val chainHeader: ChainHeader?,
                            var showUndoRemovingRecommendedZapView: Boolean? = false, val name : String?,
                            val maxClickCount : Int = 0, val maxImpressionCount : Int = 0, val cards : List<BannerCard> = emptyList(),
                            val widgetType : String?, var metaData : Any?, val width : Double =  0.0, val headerText : String? = null,
                            val aspectRatio:Float = 1f

) : BaseFeedObject()

@Keep
data class BannerCard(val cardHeader : CardMeta, val deepLink : String, val imageUrl : String)

@Keep
data class CardMeta(val iconUrl : String, val text : String)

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
}

fun isSupportedWidget(widgetType: String?): Boolean {
     return WidgetType.values().firstOrNull { it.type == widgetType } != null
}

