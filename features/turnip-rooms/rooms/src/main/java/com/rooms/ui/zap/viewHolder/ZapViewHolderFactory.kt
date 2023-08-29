package com.rooms.ui.zap.viewHolder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.example.rooms_ui.R
import com.rooms.database.zapReaction.ZapReactionItem
import com.rooms.network.data.zap.BaseFeedObject
import com.rooms.network.data.zap.data.ZapChainObject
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

                else -> TurnipParentZapViewHolder(
                    DataBindingUtil.inflate(inflater, R.layout.zap_list_view_item,parent,false),
                    reactionList,
                    feedType
                )
            }
        return holderOriginal
    }
    fun getViewType(zap: BaseFeedObject): Int {
        return getZapType(zap).value
    }

    /**
     * Return the type of zap as [ZapType].
     */
    fun getZapType(zap: BaseFeedObject): ZapType {
        if (zap is ZapChainObject) {
            return if (zap.zaps.size > 1) ZapType.ZAPBACK else ZapType.ORIGINAL
        }
        val type: ZapType = when (ZapType.from(zap.type)) {
            ZapType.ORIGINAL-> ZapType.ORIGINAL
            ZapType.ZAPBACK-> ZapType.ZAPBACK
            ZapType.GRAND_PARENT-> ZapType.GRAND_PARENT
            ZapType.HEADER-> ZapType.HEADER
            ZapType.SUGGESTED_PROFILE-> ZapType.SUGGESTED_PROFILE

            else -> ZapType.UNKNOWN
        }
        return type
    }
}