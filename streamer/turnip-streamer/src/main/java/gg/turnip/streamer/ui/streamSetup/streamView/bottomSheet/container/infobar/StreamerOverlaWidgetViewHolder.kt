package gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.infobar

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.widget.ImageView
import androidx.core.graphics.drawable.toBitmap
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.streamer.db.CustomBanner
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.ImageUtil
import kotlinx.android.synthetic.main.fragment_streamer_overlay_turnip_banner_item.view.*

abstract class BaseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    abstract fun bind(data: Any?)
}

class InfoBarBannerViewHolder(
    itemView: View,
    val itemSelectedListener: (widget: InfoBarBanner) -> Unit
) :
    BaseViewHolder(itemView) {
    override fun bind(data: Any?) {
        val widget = data as InfoBarBanner
        (itemView.widget_image as ImageView).background =
            itemView.resources.getDrawable(widget.image)
        itemView.setOnClickListener {
            itemSelectedListener(widget)
            AnalyticsApiImpl.track(itemView.context, Constants.TRACK_SELECT_INFOBAR)
        }
    }
}

class AddNewOverlayViewHolder(itemView: View, val addNewOverlaySelectedListener: () -> Unit) :
    BaseViewHolder(itemView) {
    override fun bind(data: Any?) {
        itemView.setOnClickListener {
            addNewOverlaySelectedListener()
        }
    }
}

class CustomBannerViewHolder(
    itemView: View,
    val customOverlaySelectedListener: (uri: Uri, view: View) -> Unit
) :
    BaseViewHolder(itemView) {
    override fun bind(data: Any?) {
        val context = itemView.context
        val widget = data as CustomBanner
        val imageUri: Uri = Uri.parse(widget.imageUri)
        try {
            val bitmap = ImageUtil.getBitmapFromUri(context,imageUri)
            val screenWidth = context.resources.displayMetrics.widthPixels
            (itemView.widget_image as ImageView).setImageDrawable(
                (ImageUtil.scaleKeepingAspect(
                    itemView.resources,
                    bitmap,
                    screenWidth
                ))
            )
        } catch (e: Exception) {
            try {
                val drawable= Drawable.createFromStream(context.contentResolver.openInputStream(imageUri),null)
                itemView.widget_image.setImageDrawable(drawable)
            } catch (e : Exception) {
                Log.e("ImageView",e.localizedMessage,e)
            }
        }
        itemView.setOnClickListener {
            customOverlaySelectedListener(imageUri, itemView)
        }
    }
}