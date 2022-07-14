package com.rooms.ui.club.zap.adapter

import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.RecyclerView
import com.rooms.network.data.zap2.ZapDetails

abstract class ZapBaseViewHolder(viewDataBinding: ViewDataBinding) :
    RecyclerView.ViewHolder(viewDataBinding.root) {
    abstract fun bind(data: ZapDetails)
}