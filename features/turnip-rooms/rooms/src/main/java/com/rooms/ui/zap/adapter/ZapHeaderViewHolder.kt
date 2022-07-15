package com.rooms.ui.zap.adapter

import androidx.databinding.ViewDataBinding
import androidx.databinding.library.baseAdapters.BR
import com.rooms.network.data.zap2.ZapDetails

class ZapHeaderViewHolder (viewDataBinding: ViewDataBinding) :
    ZapBaseViewHolder(viewDataBinding) {

    val binding: ViewDataBinding = viewDataBinding

    override fun bind(data: ZapDetails) {
        binding.setVariable(BR.zapDetails, data)
    }
}