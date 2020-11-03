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
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.streamer.db.CustomBanner
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.ImageUtil
import kotlinx.android.synthetic.main.fragment_streamer_overlay_turnip_banner_item.view.*

abstract class BaseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    abstract fun bind( data :Any?)
}

class InfoBarBannerViewHolder(itemView: View, val itemSelectedListener: (widget: InfoBarBanner) -> Unit) :
        BaseViewHolder(itemView) {
    override fun bind(data: Any?) {
        val widget = data as InfoBarBanner
        (itemView.widget_image as ImageView).background = itemView.resources.getDrawable(widget.image)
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

class CustomBannerViewHolder(itemView: View, val customOverlaySelectedListener: (uri : Uri, view: View) -> Unit) :
        BaseViewHolder(itemView) {
    override fun bind(data: Any?) {
        val widget = data as CustomBanner
        val imageUri : Uri = Uri.parse(widget.imageUri)
        // TODO : Put try catch for the uri not found
        val inputStream =  itemView.context.contentResolver.openInputStream(imageUri)
        val drawable = Drawable.createFromStream(inputStream, imageUri.toString())
        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(itemView.context.contentResolver, imageUri))
        } else {
            MediaStore.Images.Media.getBitmap(itemView.context.contentResolver, imageUri)
        }
        val screenWidth = itemView.context.resources.displayMetrics.widthPixels
//        val screenHeight = itemView.context.resources.displayMetrics.heightPixels
//        (itemView.widget_image as ImageView).setImageDrawable(scaleKeepingAspect(itemView.resources,bitmap,screenWidth,160))
//        (itemView.widget_image as ImageView).background = drawable
        (itemView.widget_image as ImageView).setImageDrawable((ImageUtil.scaleKeepingAspect( itemView.resources,
            bitmap,
            screenWidth
        )))
        itemView.setOnClickListener {
            customOverlaySelectedListener(imageUri,itemView)
        }
    }


//    private fun scaleKeepingAspect(
//        res : Resources,
//        bitmap: Bitmap,
//        dstWidth: Int,
//        dstHeight: Int
//    ): BitmapDrawable? {
//        var b = bitmap
//        val scaleX = dstWidth.toFloat() / b.width
//        val scaleY = dstHeight.toFloat() / b.height
//        val scale = if (scaleX < scaleY) scaleX else scaleY
//        val sclWidth = Math.round(scale * b.width)
//        val sclHeight = Math.round(scale * b.height)
//        b = Bitmap.createScaledBitmap(b, sclWidth, sclHeight, false)
//
//        val pixels = IntArray(sclWidth * sclHeight)
//        b.getPixels(pixels, 0, sclWidth, 0, 0, sclWidth, sclHeight)
//        b = Bitmap.createBitmap(dstWidth, dstHeight, b.config)
//        b.setPixels(
//            pixels,
//            0,
//            sclWidth,
//            (dstWidth - sclWidth) / 2,
//            (dstHeight - sclHeight) / 2,
//            sclWidth,
//            sclHeight
//        )
//        return BitmapDrawable(res, Bitmap.createBitmap(b))
//    }
}