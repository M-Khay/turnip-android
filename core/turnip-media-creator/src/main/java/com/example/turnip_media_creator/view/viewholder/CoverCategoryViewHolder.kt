package com.example.turnip_media_creator.view.viewholder

import android.util.Log
import androidx.databinding.ViewDataBinding
import com.example.turnip_media_creator.BR
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.CategoryCoverDetails
import com.example.turnip_media_creator.data.CoverListForCategoryBody
import com.example.turnip_media_creator.view.OnItemClickListenerWithMultipleData
import com.example.turnip_media_creator.view.adapter.CoverClickIdentifier
import com.example.turnip_media_creator.view.widgets.CoverCategoryView

class CoverCategoryViewHolder(
    viewDataBinding: ViewDataBinding,
    val logViewCoverEvent: (List<Pair<CategoryCoverDetails,Int>>, Int, String?) -> Unit
) : BaseViewHolder(viewDataBinding) {

    val binding: ViewDataBinding = viewDataBinding

    val rootView : CoverCategoryView = binding.root as CoverCategoryView
    init {
        clickableViewMap[CoverClickIdentifier.SeeALLCoversForCategory.name]= rootView.findViewById(R.id.categorySeeAll)
        clickableViewMap[CoverClickIdentifier.CategoryName.name]= rootView.findViewById(R.id.categoryTitle)
    }
    override fun bind(data: CoverListForCategoryBody, position: Int) {
        Log.d("mukesh", "bind: $position")
        binding.setVariable(BR.categoryDetails,data)
        rootView.setCategoryIndex(position)
    }

    fun setOnCoverSelectedClickListener(onCoverSelectedClickListener: OnItemClickListenerWithMultipleData<CategoryCoverDetails,CoverListForCategoryBody?>?,position: Int){
        rootView.setOnCoverSelectedClickListener(onCoverSelectedClickListener,position)
        rootView.setViewCoverFunction(logViewCoverEvent)
    }

}