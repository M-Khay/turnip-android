package com.rooms.ui.zap.viewHolder

import androidx.databinding.ViewDataBinding
import androidx.databinding.library.baseAdapters.BR
import com.example.rooms_ui.R

import com.rooms.network.data.zap.ZapFeedChainItem
import com.rooms.ui.zap.adapter.ZapViewClickableIdentifiers
import com.rooms.ui.zap.widgets.ExploreWidgetInFeedView

class ExploreWidgetViewHolder(viewDataBinding: ViewDataBinding) : BaseViewHolder(viewDataBinding) {

    val binding : ViewDataBinding  = viewDataBinding
    val rootView : ExploreWidgetInFeedView =  binding.root as ExploreWidgetInFeedView

    init {
        clickableViewMap[ZapViewClickableIdentifiers.VIEW_EXPLORE_FEED.name] = rootView.findViewById(R.id.exploreWidgetVideoView)

    }
    override fun bind(data: ZapFeedChainItem, position: Int) {
            binding.setVariable(BR.baseFeedObject,data)

    }

    override fun closeAllOpenFloatingViews() {
    }
}
