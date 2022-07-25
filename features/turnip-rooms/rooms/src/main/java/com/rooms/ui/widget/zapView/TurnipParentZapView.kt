package com.rooms.ui.widget.zapView

import android.content.Context
import android.os.Build
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.databinding.DataBindingUtil
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.TpParentZapViewBinding
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.database.DataSnapshot
import com.rooms.network.data.zap2.ParentZapDetails
import com.rooms.network.data.zap2.ZapBackCountDetails
import com.rooms.network.data.zap2.ZapDetails
import com.rooms.util.DateTimeUtil
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs
import kotlinx.android.synthetic.main.tp_parent_zap_view.view.*

class TurnipParentZapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = gg.turnip.chat.ui.R.attr.sb_message_user_style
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


    override fun drawZap(zapDetails: ZapDetails) {
        val parentZapDetails = zapDetails as ParentZapDetails

        binding.name.text = parentZapDetails.userUsername
        binding.date.text =
            DateTimeUtil.getFormattedDateAndTimeAsHoursAgo(parentZapDetails.timestamp)

        Glide.with(context).load(parentZapDetails.userProfilePic)
            .circleCrop()
            .into(binding.userImage)

        fetchZapBackCounts(zapDetails)

        if (zapDetails.deleted == false) {
            Glide.with(context).load(parentZapDetails.imageUrl)
                .transform(CenterCrop(), RoundedCorners(48))
                .into(binding.originalZap)

            binding.originalZap.visibility = View.VISIBLE
            binding.deletedZapView.visibility = View.GONE

            if (zapDetails.userId == Prefs.getString(Constants.USER_ID))
                binding.zapOptions.visibility = View.VISIBLE
            else {
                binding.zapOptions.visibility = View.GONE
            }
            binding.zapOptions.setOnClickListener {
                if (deleteZapContainer.visibility == View.VISIBLE) {
                    deleteZapContainer.visibility = View.GONE
                } else {
                    deleteZapContainer.visibility = View.VISIBLE
                }
            }
            binding.zapBack.visibility = View.VISIBLE
        } else {
            binding.originalZap.visibility = View.GONE
            binding.deletedZapView.visibility = View.VISIBLE
            binding.zapBack.visibility = View.GONE
            Glide.with(context).load(R.drawable.ic_deleted_parent_zap)
                .transform( RoundedCorners(48))
                .into(binding.deletedZapView)
        }

    }


    private fun fetchZapBackCounts(data: ZapDetails) {
        if (data.clubId != null && data._id != null)
            TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.getZapBackCounts(
                clubId = data.clubId, zapId = data._id,
                zapBackCountOnCompleteListener
            )
    }

    private val zapBackCountOnCompleteListener: OnCompleteListener<DataSnapshot> =
        OnCompleteListener<DataSnapshot> { zapBackDetails ->
            try {
                zapBackDetails.result?.getValue(ZapBackCountDetails::class.java)?.let { info ->
                    if (info.zapBackCount > 0) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            binding.zapBackCount.setTextAppearance(R.style.Rubik14spWhiteNormal)
                        }
                        if (info.zapBackCount == 1) {
                            binding.zapBackCount.text = " ${info.zapBackCount.toString()} zap "
                        } else {
                            binding.zapBackCount.text = " ${info.zapBackCount.toString()} zaps "
                        }
                        binding.zapBackCount.setCompoundDrawablesWithIntrinsicBounds(
                            R.drawable.ic_zap_icon_active,
                            0,
                            0,
                            0
                        )
//                        binding.zapBackCount.setCompoundDrawables(context.resources.getDrawable(R.drawable.ic_zap_icon_active),0,0,0)
                    } else {
                        binding.zapBackCount.text = "No Zaps Yet"
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            binding.zapBackCount.setTextAppearance(R.style.Rubik14spGreyMediumNormal)
                        }
                        binding.zapBackCount.setCompoundDrawablesWithIntrinsicBounds(
                            R.drawable.ic_zap_icon_inactive,
                            0,
                            0,
                            0
                        )

                    }
                }
            } catch (e: java.lang.Exception) {
            }
        }
}