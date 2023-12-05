package com.rooms.ui.zap.viewHolder

import androidx.databinding.ViewDataBinding
import androidx.databinding.library.baseAdapters.BR
import com.rooms.network.data.zap.UserInterestFeedObject
import com.rooms.network.data.zap.ZapFeedChainItem
import gg.turnip.auth.network.data.UserInterestObject
import com.rooms.ui.zap.adapter.OnItemClickListener
import com.rooms.ui.zap.adapter.ZapViewClickableIdentifiers
import com.rooms.ui.zap.widgets.UserInterestWidgetView
import kotlinx.android.synthetic.main.user_interest_widget_view.view.*

class UserInterestWidgetViewHolder (viewDataBinding: ViewDataBinding) : BaseViewHolder(viewDataBinding) {

    val binding : ViewDataBinding  = viewDataBinding
    val rootView : UserInterestWidgetView = binding.root as UserInterestWidgetView
    init {
        clickableViewMap[ZapViewClickableIdentifiers.VIEW_ALL_INTEREST_ITEM.name] = rootView
        clickableViewMap[ZapViewClickableIdentifiers.INTEREST_ADDING_DONE.name] = rootView.tapToExplore
    }
    override fun bind(data: ZapFeedChainItem, position: Int) {
        if (data.metaData is UserInterestFeedObject) {
            binding.setVariable(BR.interestWidgetDetails,data.metaData)
            binding.setVariable(BR.viewPositionInList,position)
        } else {
            binding.setVariable(BR.interestWidgetDetails,UserInterestFeedObject())
            binding.setVariable(BR.viewPositionInList,position)
        }
    }

    override fun closeAllOpenFloatingViews() {
    }

    fun setOnInterestItemClickListener(onUserInterestItemClickListener: OnItemClickListener<UserInterestObject>?) {
            rootView.setOnUserInterestItemClickListener(onUserInterestItemClickListener)
    }
}