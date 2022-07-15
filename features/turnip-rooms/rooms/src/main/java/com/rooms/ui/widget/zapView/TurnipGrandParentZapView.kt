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
import com.example.rooms_ui.databinding.TurnipGrandParentZapViewBinding
import com.rooms.network.data.zap2.GrandParentZapDetails
import com.rooms.network.data.zap2.ParentZapDetails
import com.rooms.network.data.zap2.ZapDetails
import com.rooms.ui.room.report.USER_ID
import com.rooms.util.DateTimeUtil
import gg.turnip.streamer.utils.Prefs

class TurnipGrandParentZapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int =  gg.turnip.chat.ui.R.attr.sb_message_user_style
) : TurnipZapBaseView(context, attrs, defStyle) {

    private val binding: TurnipGrandParentZapViewBinding

    init {
        binding = DataBindingUtil.inflate(
            LayoutInflater.from(getContext()),
            R.layout.turnip_grand_parent_zap_view,
            this,
            true
        )
    }

    override fun getBinding(): TurnipGrandParentZapViewBinding {
        return binding
    }

    override fun getLayout(): View {
        return binding.root
    }


    override fun drawZap(zapDetails: ZapDetails){
        val originalZapDetails = zapDetails

        binding.name.text= originalZapDetails.userUsername
        binding.date.text= DateTimeUtil.getFormattedDateAndTimeAsHoursAgo(originalZapDetails.timestamp)
//        binding.date.text= DateTimeUtil.getFormattedDateAndTimeAsHoursAgo(originalZapDetails.updatedAt)
        Glide.with(context).load(originalZapDetails.userProfilePic)
            .circleCrop()
            .into(binding.userImage)
        Glide.with(context).load(originalZapDetails.imageUrl)
            .transform(CenterCrop(), RoundedCorners(48))
            .into(binding.originalZap)

    }


}