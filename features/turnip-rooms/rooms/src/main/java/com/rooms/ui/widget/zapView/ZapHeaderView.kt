package com.rooms.ui.widget.zapView

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.databinding.DataBindingUtil
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.ZapHeaderViewBinding
import com.rooms.network.data.zap2.ParentZapDetails
import com.rooms.network.data.zap2.ZapDetails
import com.rooms.network.data.zap2.ZapHeaderDetails
import com.rooms.util.DateTimeUtil

class ZapHeaderView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int =  gg.turnip.chat.ui.R.attr.sb_message_user_style
) : TurnipZapBaseView(context, attrs, defStyle) {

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


    override fun drawZap(zapDetails: ZapDetails){
        val zapHeaderDetails = zapDetails as ZapHeaderDetails
        binding.title.text= zapHeaderDetails.headerTitle
    }


}