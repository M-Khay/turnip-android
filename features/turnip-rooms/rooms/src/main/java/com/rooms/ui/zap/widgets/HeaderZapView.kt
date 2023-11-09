package com.rooms.ui.zap.widgets

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.databinding.DataBindingUtil
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.ZapHeaderViewBinding
import com.rooms.network.data.zap.ZapDetails
import com.rooms.network.data.zap.ZapFeedChainItem
import com.rooms.network.data.zap.ZapHeaderDetails
import com.rooms.network.data.zap.data.ChainHeader

class HeaderZapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int =  gg.turnip.chat.ui.R.attr.sb_message_user_style
) : TurnipBaseZapView(context, attrs, defStyle) {

    private val binding: ZapHeaderViewBinding

    init {
        binding = DataBindingUtil.inflate(
            LayoutInflater.from(getContext()),
            R.layout.zap_header_view,
            this,
            true
        )
    }

    override fun getBinding(): ZapHeaderViewBinding {
        return binding
    }

    override fun getLayout(): View {
        return binding.root
    }


    override fun drawZap(feedItem: ZapFeedChainItem) {
        val zapHeaderDetails = feedItem.zaps[0];
        binding.title.text= zapHeaderDetails.subText
    }


}