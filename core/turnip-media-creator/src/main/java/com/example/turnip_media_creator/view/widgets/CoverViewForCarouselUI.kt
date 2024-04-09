package com.example.turnip_media_creator.view.widgets

import android.content.Context
import android.content.res.Resources
import android.graphics.Point
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import androidx.constraintlayout.widget.ConstraintLayout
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


class CoverViewForCarouselUI @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = R.attr.sb_message_user_style
) : CoverBaseView(context, attrs, defStyle) {
    private val binding: com.example.turnip_media_creator.databinding.CoverViewForCarouselUiBinding

    init {
        binding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.cover_view_for_carousel_ui,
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
        binding.coverPreviewIV.visibility = View.INVISIBLE
        val imageViewLayoutParams = setCoverImageViewDimension(binding.coverPreviewIV, width)
        if (width >= .5) {
            binding.proTag.setImageResource(R.drawable.ic_not_purchagsed_pro_size_large)
        } else {
          binding.proTag.setImageResource(R.drawable.ic_not_purchagsed_pro_size_small)
        }
        imageViewLayoutParams.setMargins(dpToPx(12f, context), 0, 0, 0)
        var cornerRadius = getCornerRadius(width)


        Glide.with(context).load(coverDetails.thumbnailUrl)
            .transform(RoundedCorners(cornerRadius),FitCenter())
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .into(object : CustomTarget<Drawable>() {
                override fun onLoadFailed(errorDrawable: Drawable?) {
                    binding.coverPreviewIV.visibility = View.VISIBLE
                    Glide.with(context).load(coverDetails.url)
                        .transform(RoundedCorners(cornerRadius))
                        .into(binding.coverPreviewIV)
                    binding.categoryPageShimmer.stopShimmer()
                    binding.categoryPageShimmer.visibility = View.GONE
                }

                override fun onResourceReady(
                    resource: Drawable,
                    transition: Transition<in Drawable>?
                ) {
                    binding.coverPreviewIV.setImageDrawable(resource)
                    binding.categoryPageShimmer.stopShimmer()
                    binding.coverPreviewIV.visibility = View.VISIBLE
                    binding.categoryPageShimmer.visibility = View.GONE
                }

                override fun onLoadCleared(placeholder: Drawable?) {
                }
            })

    }

    fun dpToPx(dp: Float, context: Context): Int = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        dp,
        context.resources.displayMetrics
    ).toInt()

    private fun getCornerRadius(requiredWidth: Double):Int{

        val maxCornerRadius = 52
        return  (maxCornerRadius*requiredWidth).toInt()

    }

    private fun setCoverImageViewDimension(
        view: View,
        requiredWidth: Double
    ): ConstraintLayout.LayoutParams {
        var coverWidthToScreenPercent = requiredWidth
        val coverWidthToHeightRation = 1.33 // 4:3
        val density = Resources.getSystem().displayMetrics.density
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val display = windowManager.getDefaultDisplay();
        val size = Point();
        display.getSize(size);
        val screenwidth = size.x
        val widthInPixel :Int =(screenwidth * requiredWidth).toInt()
        val www = "432".toInt()
        view.layoutParams.width = widthInPixel.toInt()
        view.layoutParams.height =
            (widthInPixel*coverWidthToHeightRation).toInt()
        return view.layoutParams as ConstraintLayout.LayoutParams
    }

    fun isImageLoaded() = binding.categoryPageShimmer.visibility == View.GONE


}