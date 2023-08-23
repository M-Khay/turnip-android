package com.rooms.ui.zap.viewHolder

import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.RecyclerView
import com.rooms.network.data.zap.BaseFeedObject
import com.rooms.network.data.zap.ZapDetails
import java.util.concurrent.ConcurrentHashMap

abstract class BaseViewHolder(viewDataBinding: ViewDataBinding) :
    RecyclerView.ViewHolder(viewDataBinding.root) {

    //list for multiple views to have same listener/action
    var clickableViewMap: MutableMap<String, Any> = ConcurrentHashMap()

    abstract fun bind(data: BaseFeedObject, position : Int)

    abstract fun closeAllOpenFloatingViews()

}