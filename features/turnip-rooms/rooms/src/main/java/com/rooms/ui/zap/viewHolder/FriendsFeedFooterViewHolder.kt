package com.rooms.ui.zap.viewHolder

import androidx.databinding.ViewDataBinding
import androidx.databinding.library.baseAdapters.BR
import com.rooms.network.data.zap.BaseFeedObject
import com.rooms.ui.zap.adapter.ZapViewClickableIdentifiers
import com.rooms.ui.zap.widgets.FriendsFeedFooterView
import kotlinx.android.synthetic.main.friends_feed_footer_view.view.*

class FriendsFeedFooterViewHolder (viewDataBinding: ViewDataBinding) : BaseViewHolder(viewDataBinding) {

    val binding : ViewDataBinding = viewDataBinding
    val rootView : FriendsFeedFooterView =  binding.root as FriendsFeedFooterView

    init {
        clickableViewMap[ZapViewClickableIdentifiers.VIEW_EXPLORE_FEED.name] = rootView.exploreWidgetIV

    }
    override fun bind(data: BaseFeedObject, position: Int) {
        binding.setVariable(BR.baseFeedObject,data)

    }

    override fun closeAllOpenFloatingViews() {
    }
}
