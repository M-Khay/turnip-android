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
import com.example.rooms_ui.databinding.TurnipZapBackViewBinding
import com.rooms.network.data.zap2.ZapBackDetails
import com.rooms.network.data.zap2.ZapDetails
import com.rooms.ui.room.report.USER_ID
import com.rooms.util.DateTimeUtil
import gg.turnip.streamer.utils.Prefs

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
        val zapBackDetails = zapDetails as ZapBackDetails
        binding.name.text= zapBackDetails.userUsername
        binding.date.text= DateTimeUtil.getFormattedDateAndTimeAsHoursAgo(zapBackDetails.timestamp)
        Glide.with(context).load(zapBackDetails.userProfilePic)
            .circleCrop()
            .into(binding.userImage)
        Glide.with(context).load(zapBackDetails.imageUrl)
            .transform(CenterCrop(), RoundedCorners(48))
            .into(binding.zapBack)

        binding.zappedUsername.text = zapBackDetails.parentZapId.userUsername
        Glide.with(context).load(zapBackDetails.parentZapId.userProfilePic)
            .circleCrop()
            .into(binding.zappedUserImage)

        Glide.with(context).load(zapBackDetails.parentZapId.imageUrl)
            .transform(CenterCrop(), RoundedCorners(48))
            .into(binding.originalZap)

        if(zapDetails.userId == Prefs.getString(USER_ID))
            binding.zapOptions.visibility = View.VISIBLE
    }


}