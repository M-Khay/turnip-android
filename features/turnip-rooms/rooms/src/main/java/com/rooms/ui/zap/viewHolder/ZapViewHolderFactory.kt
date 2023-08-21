package com.rooms.ui.zap.viewHolder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.example.rooms_ui.R
import com.rooms.database.zapReaction.ZapReactionItem
import com.rooms.network.data.zap.ZapDetails
import com.rooms.ui.zap.adapter.ZapType

object ZapViewHolderFactory {
    fun createViewHolder(
        inflater: LayoutInflater,
        parent: ViewGroup,
        viewType: ZapType?,
        reactionList: List<ZapReactionItem>,
        feedType : String
    ): ZapBaseViewHolder {
        val holderOriginal: ZapBaseViewHolder = when (viewType) {
                ZapType.ORIGINAL -> TurnipParentZapViewHolder(DataBindingUtil.inflate(inflater, R.layout.zap_list_view_item,parent,false),reactionList,feedType)
                ZapType.ZAPBACK -> TurnipZapBackViewHolder(DataBindingUtil.inflate(inflater, R.layout.zap_back_list_item_view,parent,false),reactionList,feedType)
                ZapType.GRAND_PARENT -> GrandParentZapViewHolder(DataBindingUtil.inflate(inflater, R.layout.grand_parent_list_item_view,parent,false),reactionList,feedType)
                ZapType.HEADER -> ZapHeaderViewHolder(DataBindingUtil.inflate(inflater, R.layout.zap_header_list_item_view,parent,false))

                else -> TurnipParentZapViewHolder(
                    DataBindingUtil.inflate(inflater, R.layout.zap_list_view_item,parent,false),
                    reactionList,
                    feedType
                )
            }
        return holderOriginal
    }
    fun getViewType(zap: List<ZapDetails>): Int {
        return if (zap.size == 1) {
            getZapType(zap[0]).value
        } else {
            ZapType.ZAPBACK.value
        }
    }

    /**
     * Return the type of zap as [ZapType].
     */
    fun getZapType(zap: ZapDetails): ZapType {
        var type: ZapType = when (ZapType.from(zap.type)) {
            ZapType.ORIGINAL-> ZapType.ORIGINAL
            ZapType.ZAPBACK-> ZapType.ZAPBACK
            ZapType.GRAND_PARENT-> ZapType.GRAND_PARENT
            ZapType.HEADER-> ZapType.HEADER
            else -> ZapType.UNKNOWN
        }
        return type
    }
}