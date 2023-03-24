package gg.turnip.android.util

import android.widget.ImageView
import androidx.databinding.BindingAdapter
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions

object BindingAdapters {
    @JvmStatic
    @BindingAdapter("imageUrl")
    fun setImageFromUrl(imgView: ImageView, imgUrl: String?) {

        imgUrl?.let {
            Glide.with(imgView.context)
                .load(imgUrl)
                .apply(
                    RequestOptions()
                )
                .into(imgView)
        }
    }

    @JvmStatic
    @BindingAdapter("roundedImageUrl")
    fun setRoundedImageFromUrl(imgView: ImageView, imgUrl: String?) {

        Glide.with(imgView.context).load(imgUrl)
            .transform(CenterCrop(), RoundedCorners(56))
            .into(imgView)

    }
}