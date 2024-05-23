package com.rooms.ui.zap.widgets

import android.content.Context
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.databinding.DataBindingUtil
import com.bumptech.glide.Glide
import com.bumptech.glide.Priority
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.TurnipGrandParentZapViewBinding
import com.rooms.network.data.zap.ZapFeedChainItem
import com.rooms.util.ClubCommonUtil
import com.rooms.util.DateTimeUtil
import gg.turnip.chat.ui.interfaces.OnItemClickListener
import jp.wasabeef.glide.transformations.BlurTransformation

class TurnipGrandParentZapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = R.attr.sb_message_user_style
) : TurnipBaseZapView(context, attrs, defStyle) {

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


    override fun drawZap(feedItem: ZapFeedChainItem) {
        val originalZapDetails = feedItem.zaps!!.get(0)
        ClubCommonUtil.setZapDisplayName(originalZapDetails, context,binding.name);
        binding.date.text = DateTimeUtil.formattedTimeToTimeAgo(originalZapDetails.timestamp)
//        binding.date.text= DateTimeUtil.getFormattedDateAndTimeAsHoursAgo(originalZapDetails.updatedAt)
        Glide.with(context).load(originalZapDetails.userProfilePic)
            .circleCrop()
            .into(binding.userImage)

        Glide.with(context).load(originalZapDetails.fileUrl)
            .transform(CenterCrop(), RoundedCorners(48))
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .thumbnail(
                Glide.with(context).load(originalZapDetails.fileThumbnailUrl)
                    .priority(Priority.IMMEDIATE)
                    .transform(
                        BlurTransformation(25),
                        CenterCrop(),
                        RoundedCorners(48)
                    ).addListener( object : RequestListener<Drawable> {
                        override fun onLoadFailed(
                            e: GlideException?,
                            model: Any?,
                            target: Target<Drawable>?,
                            isFirstResource: Boolean
                        ): Boolean {
                            return false
                        }

                        override fun onResourceReady(
                            resource: Drawable?,
                            model: Any?,
                            target: Target<Drawable>?,
                            dataSource: DataSource?,
                            isFirstResource: Boolean
                        ): Boolean {
                            originalZapDetails.loadState = "thumbnail"
                            return false
                        }

                    })
            ).addListener( object : RequestListener<Drawable> {
                override fun onLoadFailed(
                    e: GlideException?,
                    model: Any?,
                    target: Target<Drawable>?,
                    isFirstResource: Boolean
                ): Boolean {
                    return false
                }

                override fun onResourceReady(
                    resource: Drawable?,
                    model: Any?,
                    target: Target<Drawable>?,
                    dataSource: DataSource?,
                    isFirstResource: Boolean
                ): Boolean {
                    originalZapDetails.loadState = "image"
                    return false
                }

            })
            .into(binding.imageOriginalZap)

        if (originalZapDetails.deleted == false) {
            binding.imageOriginalZap.visibility = View.VISIBLE
            binding.viewOriginal.visibility = View.VISIBLE
            binding.deletedZapView.visibility = View.GONE

        } else {
            binding.imageOriginalZap.visibility = View.GONE
            binding.viewOriginal.visibility = View.GONE
            binding.deletedZapView.visibility = View.VISIBLE
            Glide.with(context).load(R.drawable.ic_deleted_parent_zap)
                .transform(RoundedCorners(48))
                .into(binding.deletedZapView)
        }
    }

    fun showAllReactions(zapReactionClickListener: OnItemClickListener<String>) {

    }


    fun closeAllOpenFloatingViews() {
        binding.deletedZapView.visibility = View.GONE
    }


}