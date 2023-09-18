package com.rooms.ui.zap.viewHolder

import androidx.databinding.ViewDataBinding
import androidx.databinding.library.baseAdapters.BR

import com.rooms.network.data.zap.BaseFeedObject
import com.rooms.ui.zap.adapter.ZapViewClickableIdentifiers
import com.rooms.ui.zap.widgets.ExploreWidgetInFeedView
import kotlinx.android.synthetic.main.explore_widget_view.view.*
import kotlinx.android.synthetic.main.turnip_grand_parent_zap_view.view.*

class ExploreWidgetViewHolder(viewDataBinding: ViewDataBinding) : BaseViewHolder(viewDataBinding) {

    val binding : ViewDataBinding  = viewDataBinding
    val rootView : ExploreWidgetInFeedView =  binding.root as ExploreWidgetInFeedView

    init {
        clickableViewMap[ZapViewClickableIdentifiers.VIEW_EXPLORE_FEED.name] = rootView.exploreWidgetVideoView

    }
    override fun bind(data: BaseFeedObject, position: Int) {
            binding.setVariable(BR.baseFeedObject,data)

    }

    override fun closeAllOpenFloatingViews() {
    }
}
