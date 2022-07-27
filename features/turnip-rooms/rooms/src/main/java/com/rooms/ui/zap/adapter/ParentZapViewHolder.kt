package com.rooms.ui.zap.adapter

import androidx.databinding.ViewDataBinding
import androidx.databinding.library.baseAdapters.BR
import com.rooms.network.data.zap2.ZapDetails
import com.rooms.ui.widget.zapView.TurnipParentZapView
import kotlinx.android.synthetic.main.tp_parent_zap_view.view.*

class ParentZapViewHolder(viewDataBinding: ViewDataBinding) :
    ZapBaseViewHolder(viewDataBinding) {

    val binding: ViewDataBinding = viewDataBinding
    init {
        val rootView : TurnipParentZapView = binding.root as TurnipParentZapView
//        clickableViewMap.
        clickableViewMap[ZapViewClickableIdentifiers.PostZapBack.name] =rootView.zap_back
        clickableViewMap[ZapViewClickableIdentifiers.ViewZapBack.name] =rootView.zapBackCount
        clickableViewMap[ZapViewClickableIdentifiers.ViewZapOptions.name] =rootView.deleteZapContainer
        clickableViewMap[ZapViewClickableIdentifiers.ViewZapDepth.name] =rootView.zapDepth
    }


    override fun bind(data: ZapDetails) {
        binding.setVariable(BR.zapDetails, data)
    }
}