package com.rooms.ui.zap.widgets

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.databinding.BindingAdapter
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FriendsFeedFooterViewBinding
import com.rooms.network.data.zap.BaseFeedObject

class FriendsFeedFooterView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = gg.turnip.chat.ui.R.attr.sb_message_user_style
) : TurnipBaseFeedView(context, attrs, defStyle) {
    private val binding: FriendsFeedFooterViewBinding

    init {
        binding= DataBindingUtil.inflate(LayoutInflater.from(getContext()),
        R.layout.friends_feed_footer_view, this, true)
    }
    override fun getLayout(): View? {
        return binding.root
    }

    override fun getBinding(): ViewDataBinding? {
        return binding
    }

    private fun drawZap(baseFeedObject: BaseFeedObject) {
        // draw the view from object, nothing really to be consumed from object
        // hence we currently used baseFeedObject
    }

    companion object {
        @JvmStatic
        @BindingAdapter("feedFooterObject")
        fun draw(friendsFeedFooterView: FriendsFeedFooterView, baseFeedObject: BaseFeedObject) {
            friendsFeedFooterView.drawZap(baseFeedObject)
        }

    }

}