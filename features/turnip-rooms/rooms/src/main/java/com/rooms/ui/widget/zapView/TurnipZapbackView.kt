package com.rooms.ui.widget.zapView

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.databinding.DataBindingUtil
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.TurnipZapBackViewBinding
import com.rooms.network.data.zap2.ZapBackDetails
import com.rooms.network.data.zap2.ZapDetails

class TurnipZapbackView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int =  gg.turnip.chat.ui.R.attr.sb_message_user_style
) : TurnipZapBaseView(context, attrs, defStyle) {

    private val binding: TurnipZapBackViewBinding

    init {
        binding = DataBindingUtil.inflate(
            LayoutInflater.from(getContext()),
            R.layout.turnip_zap_back_view,
            this,
            true
        )
    }

    override fun getBinding(): TurnipZapBackViewBinding {
        return binding
    }

    override fun getLayout(): View {
        return binding.root
    }


    override fun drawZap(zapDetails: ZapDetails){
        val zazBack = zapDetails as ZapBackDetails
        binding.name.text= zapDetails.userUsername
        binding.name2.text= zapDetails.createdAt
    }


}