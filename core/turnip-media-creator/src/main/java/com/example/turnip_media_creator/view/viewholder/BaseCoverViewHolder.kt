package com.example.turnip_media_creator.view.viewholder

import android.view.View
import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.RecyclerView
import com.example.turnip_media_creator.BR
import com.example.turnip_media_creator.data.CategoryCoverDetails
import com.example.turnip_media_creator.view.OnItemClickListener
import java.util.concurrent.ConcurrentHashMap

abstract class BaseCoverViewHolder(viewDataBinding: ViewDataBinding) : RecyclerView.ViewHolder(viewDataBinding.root)  {
    var clickableViewMap: MutableMap<String, View> = ConcurrentHashMap()

    abstract  fun bind(data: CategoryCoverDetails, position: Int, coverWidth:Double)

}