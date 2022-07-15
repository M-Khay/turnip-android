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
import com.example.rooms_ui.databinding.TpParentZapViewBinding
import com.rooms.network.data.zap2.ParentZapDetails
import com.rooms.network.data.zap2.ZapDetails
import com.rooms.ui.room.report.USER_ID
import com.rooms.util.DateTimeUtil
import gg.turnip.streamer.utils.Prefs

class TurnipParentZapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int =  gg.turnip.chat.ui.R.attr.sb_message_user_style
) : TurnipZapBaseView(context, attrs, defStyle) {

    private val binding: TpParentZapViewBinding

    init {
        binding = DataBindingUtil.inflate(
            LayoutInflater.from(getContext()),
            R.layout.tp_parent_zap_view,
            this,
            true
        )
    }

    override fun getBinding(): TpParentZapViewBinding {
        return binding
    }

    override fun getLayout(): View {
        return binding.root
    }


    override fun drawZap(zapDetails: ZapDetails){
        val parentZapDetails = zapDetails as ParentZapDetails

        binding.name.text= parentZapDetails.userUsername
        binding.date.text= DateTimeUtil.getFormattedDateAndTimeAsHoursAgo(parentZapDetails.timestamp)
//        binding.date.text= DateTimeUtil.getFormattedDateAndTimeAsHoursAgo(originalZapDetails.updatedAt)
        Glide.with(context).load(parentZapDetails.userProfilePic)
            .circleCrop()
            .into(binding.userImage)
        Glide.with(context).load(parentZapDetails.imageUrl)
            .transform(CenterCrop(), RoundedCorners(48))
            .into(binding.originalZap)

        if(zapDetails.userId == Prefs.getString(USER_ID))
            binding.zapOptions.visibility = View.VISIBLE



    }


}