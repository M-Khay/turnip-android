package com.example.turnip_media_creator.view.viewholder

import androidx.databinding.ViewDataBinding
import com.example.turnip_media_creator.BR
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.CategoryCoverDetails
import com.example.turnip_media_creator.view.adapter.CoverClickIdentifier
import com.example.turnip_media_creator.view.widgets.CoverViewForCarouselUI

class CoversForCarouselUIViewHolder(viewDataBinding: ViewDataBinding) : BaseCoverViewHolder(viewDataBinding)  {

    val  binding : ViewDataBinding = viewDataBinding
    val rootView : CoverViewForCarouselUI =  binding.root as CoverViewForCarouselUI
    init {
        clickableViewMap[CoverClickIdentifier.CoverSelected.name] = rootView.findViewById(R.id.coverPreviewIV)
    }
    override fun bind(data: CategoryCoverDetails, position: Int, coverWidth:Double) {
        binding.setVariable(BR.coverDetails,data)
        binding.setVariable(BR.width,coverWidth)
    }


}