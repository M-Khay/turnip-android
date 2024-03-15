package com.rooms.ui.zap.viewHolder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.example.rooms_ui.R
import com.rooms.database.zapReaction.ZapReactionItem
import com.rooms.network.data.zap.ExploreWidgetObject
import com.rooms.network.data.zap.LoadingMoreZapFeedObject
import com.rooms.network.data.zap.WidgetType
import com.rooms.network.data.zap.ZapFeedChainItem
import com.rooms.network.data.zap.ZapHeaderDetails
import com.rooms.ui.zap.adapter.ZapType

object ZapViewHolderFactory {
    fun createViewHolder(
        inflater: LayoutInflater,
        parent: ViewGroup,
        viewType: ZapType?,
        reactionList: List<ZapReactionItem>,
        feedType : String
    ): BaseViewHolder {
        val holderOriginal: BaseViewHolder = when (viewType) {

                ZapType.ORIGINAL -> TurnipParentZapViewHolder(DataBindingUtil.inflate(inflater, R.layout.zap_list_view_item,parent,false),reactionList,feedType)
                ZapType.ZAPBACK -> TurnipZapBackViewHolder(DataBindingUtil.inflate(inflater, R.layout.zap_back_list_item_view,parent,false),reactionList,feedType)
                ZapType.GRAND_PARENT -> GrandParentZapViewHolder(DataBindingUtil.inflate(inflater, R.layout.grand_parent_list_item_view,parent,false),reactionList,feedType)
                ZapType.HEADER -> ZapHeaderViewHolder(DataBindingUtil.inflate(inflater, R.layout.zap_header_list_item_view,parent,false))
                ZapType.SUGGESTED_PROFILE -> RecommendedProfileViewHolder(DataBindingUtil.inflate(inflater, R.layout.recommended_profile_list_item_view,parent,false))
                ZapType.EXPLORE_REDIRECT -> ExploreWidgetViewHolder(DataBindingUtil.inflate(inflater, R.layout.explore_widget_in_feed_list_item,parent,false))
                ZapType.USER_INTEREST_WIDGET -> UserInterestWidgetViewHolder(DataBindingUtil.inflate(inflater, R.layout.user_interest_widget_list_item_view,parent,false))
                ZapType.FRIENDS_FEED_FOOTER -> FriendsFeedFooterViewHolder(DataBindingUtil.inflate(inflater, R.layout.friends_feed_footer_list_item,parent,false))
                ZapType.EXPLORE_FEED_HEADER -> UserInterestWidgetViewHolder(DataBindingUtil.inflate(inflater, R.layout.user_interest_widget_list_item_view,parent,false))
                ZapType.LOADING_MORE_ZAPS -> LoadingMoreZapsViewHolder(DataBindingUtil.inflate(inflater, R.layout.loading_more_zaps_list_view_item,parent,false))
                ZapType.BANNER -> BannersViewHolder(DataBindingUtil.inflate(inflater, R.layout.feed_banners_list_item,parent,false),feedType)

                else -> BannersViewHolder(
                    DataBindingUtil.inflate(inflater, R.layout.feed_banners_list_item,parent,false),
                    feedType
                )
            }
        return holderOriginal
    }
    fun getViewType(zap: ZapFeedChainItem): Int {
        return getZapType(zap).value
    }

    /**
     * Return the type of zap as [ZapType].
     */
    private fun getZapType(zap: ZapFeedChainItem): ZapType {
            return if (zap.type == "widget") {
                if (zap.name == "explore_widget") {
                    ZapType.EXPLORE_REDIRECT
                } else {
                    when (zap.widgetType) {
                        WidgetType.FOLLOW_RECOMMENDATION.type -> ZapType.SUGGESTED_PROFILE
                        WidgetType.USER_INTEREST_TOPIC.type -> ZapType.EXPLORE_FEED_HEADER
                        WidgetType.USER_TOPIC.type -> ZapType.USER_INTEREST_WIDGET
                        WidgetType.BANNER.type -> ZapType.BANNER
                        else -> ZapType.UNKNOWN
                    }
                }
            } else if (zap.metaData  is LoadingMoreZapFeedObject) {
                ZapType.LOADING_MORE_ZAPS
            } else if (zap.metaData is ExploreWidgetObject) {
                ZapType.FRIENDS_FEED_FOOTER
            } else if (zap.zaps != null) {
                return if (zap.zaps.size > 1)ZapType.ZAPBACK else ZapType.ORIGINAL
            } else if (zap.metaData is ZapHeaderDetails){
                return ZapType.HEADER
            } else {
                return (ZapType.from(zap.type))
            }
    }
}