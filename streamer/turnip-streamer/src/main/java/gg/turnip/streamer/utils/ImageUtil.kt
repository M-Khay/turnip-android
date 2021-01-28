package gg.turnip.streamer.utils

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.appcompat.app.AppCompatActivity
import java.io.File
import java.io.FileOutputStream

object ImageUtil {
    const val MAX_THUMBNAIL_SIZE: Long = 2000000

    fun validateThumbnailImageProperties(imageUri: Uri, context: Context): Boolean {
        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, imageUri))
        } else {
            MediaStore.Images.Media.getBitmap(context.contentResolver, imageUri)
        }
        if (bitmap.width >= 1280 || bitmap.height >= 720)
            return false
        context.contentResolver.query(imageUri, null, null, null, null)
            ?.use { cursor ->
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                cursor.moveToFirst()
                if (cursor.getLong(sizeIndex) > MAX_THUMBNAIL_SIZE) return false
            }
        return true

    }

    fun validateOverlayImageProperties(imageUri: Uri, context: Context): Boolean {
        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, imageUri))
        } else {
            MediaStore.Images.Media.getBitmap(context.contentResolver, imageUri)
        }
        if (bitmap.width <= bitmap.height) return false

        return true
    }


    fun scaleKeepingAspect(
        res: Resources,
        bitmap: Bitmap,
        dstWidth: Int
    ): BitmapDrawable? {
        var originalBitmap = bitmap
        val scaleX = dstWidth.toFloat() / originalBitmap.width
        val scale = scaleX
        val sclWidth = Math.round(scale * originalBitmap.width)
        val sclHeight = Math.round(scale * originalBitmap.height)
        var b = Bitmap.createScaledBitmap(originalBitmap, sclWidth, sclHeight, false)
        return BitmapDrawable(res, Bitmap.createBitmap(b))
    }

    fun saveCustomOverlayBitmapFromUri(context: Context, uri: Uri): File {
        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            ImageDecoder.decodeBitmap(
                ImageDecoder.createSource(
                    context.contentResolver,
                    uri
                )
            )
        } else {
            MediaStore.Images.Media.getBitmap(
                context.contentResolver,
                uri
            )
        }
        val cw = ContextWrapper(context)
        val directory = cw.getDir("profile", AppCompatActivity.MODE_PRIVATE)
        if (!directory.exists()) {
            directory.mkdir()
        }
        val myCustomOverlayFile = File(directory, "custom_overlay.png")

        val fos: FileOutputStream
        try {
            fos = FileOutputStream(myCustomOverlayFile)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
            fos.close()
        } catch (e: java.lang.Exception) {
            Log.e("SAVE_IMAGE", e.message!!, e)
        }
        return myCustomOverlayFile
    }


}