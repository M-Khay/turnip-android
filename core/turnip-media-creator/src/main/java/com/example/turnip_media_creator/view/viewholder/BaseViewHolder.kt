package com.example.turnip_media_creator.view.viewholder

import android.view.View
import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.RecyclerView
import com.example.turnip_media_creator.data.CategoryListForCoverClassBody
import com.example.turnip_media_creator.data.CoverListForCategoryBody
import java.util.concurrent.ConcurrentHashMap

abstract class BaseViewHolder(viewDataBinding: ViewDataBinding): RecyclerView.ViewHolder(viewDataBinding.root)  {

    //list for multiple views to have same listener/action
    var clickableViewMap: MutableMap<String, View> = ConcurrentHashMap()

    abstract fun bind(data: CoverListForCategoryBody, position : Int)


}