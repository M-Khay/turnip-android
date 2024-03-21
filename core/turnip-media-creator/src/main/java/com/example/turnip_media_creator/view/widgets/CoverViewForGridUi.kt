package com.example.turnip_media_creator.view.widgets

import android.content.Context
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.bitmap.FitCenter
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.CategoryCoverDetails

class CoverViewForGridUi @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = R.attr.sb_message_user_style
) : CoverBaseView(context, attrs, defStyle) {
    private val binding: com.example.turnip_media_creator.databinding.CoverViewForGridLayoutBinding

    init {
        binding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.cover_view_for_grid_layout,
            this,
            true
        )
    }

    override fun getLayout(): View? {
        return binding.root
    }

    override fun getBinding(): ViewDataBinding? {
        return binding
    }

    override fun drawView(coverDetails: CategoryCoverDetails, width: Double) {

        if(coverDetails.pro){
            binding.proTag.visibility = View.VISIBLE
        }else{
            binding.proTag.visibility = View.GONE

        }
        if (width >= .5) {
            binding.proTag.setImageResource(R.drawable.ic_not_purchagsed_pro_size_large)

        } else {
            binding.proTag.setImageResource(R.drawable.ic_not_purchagsed_pro_size_small)
        }
        binding.coverPreviewIV.visibility = View.INVISIBLE

        var cornerRadius = getCornerRadius(width)

        Glide.with(context).load(coverDetails.thumbnailUrl)
            .transform(RoundedCorners(20),FitCenter())
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .into(object : CustomTarget<Drawable>() {
                override fun onLoadFailed(errorDrawable: Drawable?) {
                    binding.coverPreviewIV.visibility = View.VISIBLE


                    Glide.with(context).load(coverDetails.url)
                        .transform(RoundedCorners(20))
                        .into(binding.coverPreviewIV)

                    binding.categoryPageShimmer.stopShimmer()
                    binding.categoryPageShimmer.visibility = View.GONE
                }

                override fun onResourceReady(
                    resource: Drawable,
                    transition: Transition<in Drawable>?
                ) {
                    binding.coverPreviewIV.setImageDrawable(resource)
                    binding.coverPreviewIV.visibility = View.VISIBLE
                    binding.categoryPageShimmer.stopShimmer()
                    binding.categoryPageShimmer.visibility = View.GONE

                }

                override fun onLoadCleared(placeholder: Drawable?) {
                }
            })



    }

    private fun getCornerRadius(requiredWidth: Double):Int{

        val maxCornerRadius = 52
        return  (maxCornerRadius*requiredWidth).toInt()

    }
}