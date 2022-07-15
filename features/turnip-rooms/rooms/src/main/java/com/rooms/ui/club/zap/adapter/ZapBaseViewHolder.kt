package com.rooms.ui.club.zap.adapter

import android.view.View
import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.RecyclerView
import com.rooms.network.data.zap2.ZapDetails
import java.util.concurrent.ConcurrentHashMap

abstract class ZapBaseViewHolder(viewDataBinding: ViewDataBinding) :
    RecyclerView.ViewHolder(viewDataBinding.root) {

     var clickableViewMap: MutableMap<String, View> = ConcurrentHashMap()

    abstract fun bind(data: ZapDetails)
}