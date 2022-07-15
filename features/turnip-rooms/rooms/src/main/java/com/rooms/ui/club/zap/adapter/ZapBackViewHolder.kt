package com.rooms.ui.club.zap.adapter

import androidx.databinding.ViewDataBinding
import androidx.databinding.library.baseAdapters.BR
import androidx.recyclerview.widget.RecyclerView
import com.rooms.network.data.zap2.ZapDetails
import com.rooms.ui.widget.zapView.TurnipZapbackView
import kotlinx.android.synthetic.main.turnip_zap_back_view.view.*


class ZapBackViewHolder(viewDataBinding: ViewDataBinding) :
    ZapBaseViewHolder(viewDataBinding){

    val binding: ViewDataBinding = viewDataBinding
    init {
        val rootView : TurnipZapbackView= binding.root as TurnipZapbackView
//        clickableViewMap.
        clickableViewMap[ZapViewClickableIdentifiers.ZapBack.name] =rootView.postZapBack
    }


    override fun bind(data: ZapDetails) {
        binding.setVariable(BR.zapDetails, data)
    }
}