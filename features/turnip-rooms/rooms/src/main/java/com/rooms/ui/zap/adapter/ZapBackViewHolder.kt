package com.rooms.ui.zap.adapter

import androidx.databinding.ViewDataBinding
import androidx.databinding.library.baseAdapters.BR
import com.rooms.network.data.zap2.ZapDetails
import com.rooms.ui.widget.zapView.TurnipZapbackView
import kotlinx.android.synthetic.main.turnip_zap_back_view.view.*


class ZapBackViewHolder(viewDataBinding: ViewDataBinding) :
    ZapBaseViewHolder(viewDataBinding){

    val binding: ViewDataBinding = viewDataBinding

    init {
        val rootView : TurnipZapbackView= binding.root as TurnipZapbackView
        clickableViewMap[ZapViewClickableIdentifiers.PostZapBack.name] =rootView.postZapBack
        clickableViewMap[ZapViewClickableIdentifiers.ViewZapBack.name] =rootView.zapBackCount
        clickableViewMap[ZapViewClickableIdentifiers.ViewOriginal.name] =rootView.viewOriginalZap
        clickableViewMap[ZapViewClickableIdentifiers.ViewZapOptions.name] =rootView.deleteZapContainer
        clickableViewMap[ZapViewClickableIdentifiers.ViewZapDepth.name] =rootView.zapDepth
    }


    override fun bind(data: ZapDetails) {
        binding.setVariable(BR.zapDetails, data)
    }
}