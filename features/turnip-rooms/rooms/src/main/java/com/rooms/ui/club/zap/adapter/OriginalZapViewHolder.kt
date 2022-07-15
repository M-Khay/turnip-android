package com.rooms.ui.club.zap.adapter

import androidx.databinding.ViewDataBinding
import androidx.databinding.library.baseAdapters.BR
import com.rooms.network.data.zap2.ZapDetails
import com.rooms.ui.widget.zapView.TurnipOriginalZapView
import kotlinx.android.synthetic.main.tp_original_zap_view.view.*

class OriginalZapViewHolder(viewDataBinding: ViewDataBinding) :
    ZapBaseViewHolder(viewDataBinding) {

    val binding: ViewDataBinding = viewDataBinding
    init {
        val rootView : TurnipOriginalZapView = binding.root as TurnipOriginalZapView
//        clickableViewMap.
        clickableViewMap[ZapViewClickableIdentifiers.ZapBack.name] =rootView.postZapBack
    }


    override fun bind(data: ZapDetails) {
        binding.setVariable(BR.zapDetails, data)
    }
}