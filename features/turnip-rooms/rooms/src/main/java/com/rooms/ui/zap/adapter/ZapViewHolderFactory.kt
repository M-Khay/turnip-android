package com.rooms.ui.zap.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.example.rooms_ui.R
import com.rooms.network.data.zap2.ZapDetails
import com.rooms.ui.room.details.HeaderViewHolder

object ZapViewHolderFactory {

    fun createViewHolder(
        inflater: LayoutInflater,
        parent: ViewGroup,
        viewType: ZapType?
    ): ZapBaseViewHolder {
        val holderOriginal: ZapBaseViewHolder
        holderOriginal =
            when (viewType) {
                ZapType.ORIGINAL -> ParentZapViewHolder(DataBindingUtil.inflate(inflater, R.layout.zap_list_view_item,parent,false))
                ZapType.ZAPBACK -> ZapBackViewHolder(DataBindingUtil.inflate(inflater, R.layout.zap_back_list_item_view,parent,false))
                ZapType.GRAND_PARENT -> GrandParentZapViewHolder(DataBindingUtil.inflate(inflater, R.layout.grand_parent_list_item_view,parent,false))
                ZapType.HEADER -> ZapHeaderViewHolder(DataBindingUtil.inflate(inflater, R.layout.zap_header_list_item_view,parent,false))

                else -> ParentZapViewHolder(DataBindingUtil.inflate(inflater, R.layout.zap_list_view_item,parent,false))
            }
        return holderOriginal
    }
    fun getViewType(zap: ZapDetails): Int {
        return getZapType(zap).value
    }

    /**
     * Return the type of zap as [ZapType].
     *
     */
    fun getZapType(zap: ZapDetails): ZapType {
        var type = ZapType.UNKNOWN
        when (ZapType.from(zap.type)) {
            ZapType.ORIGINAL-> type =
                ZapType.ORIGINAL
            ZapType.ZAPBACK-> type =
                ZapType.ZAPBACK
            ZapType.GRAND_PARENT-> type =
                ZapType.GRAND_PARENT
            ZapType.HEADER-> type =
                ZapType.HEADER
            else -> type = ZapType.UNKNOWN
        }
        return type
    }
}