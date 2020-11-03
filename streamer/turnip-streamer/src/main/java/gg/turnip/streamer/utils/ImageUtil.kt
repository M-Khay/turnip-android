package gg.turnip.streamer.utils

import android.content.Context
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Build
import android.provider.MediaStore

object ImageUtil {

    fun validateThumbnailImageProperties( imageUri: Uri): Boolean {
//        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
//            ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, imageUri))
//        } else {
//            MediaStore.Images.Media.getBitmap(context.contentResolver, imageUri)
//        }
//        if (bitmap.width <= 1920 && bitmap.height <= 120) return true

        return false

    }

    fun validateOverlayImageProperties(imageUri: Uri, context: Context): Boolean {
        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, imageUri))
        } else {
            MediaStore.Images.Media.getBitmap(context.contentResolver, imageUri)
        }
        if (bitmap.width <= bitmap.height ) return false

        return true
    }


     fun scaleKeepingAspect(
        res: Resources,
        bitmap: Bitmap,
        dstWidth: Int
    ): BitmapDrawable? {
        var originalBitmap = bitmap
        val scaleX = dstWidth.toFloat() / originalBitmap.width
        val scale =  scaleX
        val sclWidth = Math.round(scale * originalBitmap.width)
        val sclHeight = Math.round(scale * originalBitmap.height)
        var  b = Bitmap.createScaledBitmap(originalBitmap, sclWidth, sclHeight, false)
        return BitmapDrawable(res, Bitmap.createBitmap(b))
    }

}