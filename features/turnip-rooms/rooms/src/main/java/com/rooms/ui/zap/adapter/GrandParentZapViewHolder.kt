package com.rooms.ui.zap.adapter

import androidx.databinding.ViewDataBinding
import androidx.databinding.library.baseAdapters.BR
import com.rooms.network.data.zap2.ZapDetails
import com.rooms.ui.widget.zapView.TurnipGrandParentZapView
import kotlinx.android.synthetic.main.turnip_grand_parent_zap_view.view.*

class GrandParentZapViewHolder (viewDataBinding: ViewDataBinding) :
    ZapBaseViewHolder(viewDataBinding) {

    val binding: ViewDataBinding = viewDataBinding
    init {
        val rootView : TurnipGrandParentZapView = binding.root as TurnipGrandParentZapView
//        clickableViewMap.
        clickableViewMap[ZapViewClickableIdentifiers.ViewOriginal.name] =rootView.viewOriginal
    }


    override fun bind(data: ZapDetails) {
        binding.setVariable(BR.zapDetails, data)
    }
}