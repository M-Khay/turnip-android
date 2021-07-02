package gg.turnip.streamer.donation

import android.content.Context
import android.content.res.Resources
import android.graphics.*
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.scale
import androidx.core.net.toUri
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.overlay.expanded.panel.donationOverlay.DONATION_PLATFORM
import gg.turnip.streamer.ui.streamSetup.streamView.*
import gg.turnip.streamer.utils.Log
import kotlin.math.sqrt

/**TODO:
 * 1) Get Donation Bitmap scaled to current screen/stream resolution
 * 2) Draw bitmap to canvas
 * 3) Calculate x, y axis for text based on scale size
 * 4) Set Text font
 * 5) Draw text on canvas at specific x,y axis
 * 6) Convert Canvas to Bitmap [Technically Donation bitmap is returned]
 */

class DonationBitmapGenerator(val context: Context, val donation: DonationEffect) {

    private val TAG = DonationBitmapGenerator::class.java.canonicalName

    /*private val donationImage = BitmapFactory.decodeResource(
        context.resources,
        donation.imageResourceId
    )

    private fun percentToWidth(value: Float): Float = value / donationImage.width
    private fun percentToHeight(value: Float): Float = value / donationImage.height
*/
    private val paint: Paint
        get() = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            //TODO: keep text size dynamic
            textSize = 200f
            color = Color.rgb(255, 255, 255)
            setShadowLayer(1f, 0f, 1f, Color.WHITE)
        }

    private fun getTextPaint(textSize: Float): Paint =Paint(Paint.ANTI_ALIAS_FLAG).apply {
        //TODO: keep text size dynamic
        this.textSize = textSize
        color = Color.rgb(255, 255, 255)
        setShadowLayer(1f, 0f, 1f, Color.WHITE)
    }

    private fun getStrokeTextPaint(textSize: Float): Paint =Paint(Paint.ANTI_ALIAS_FLAG).apply {
        //TODO: keep text size dynamic
        this.textSize = textSize
        color = Color.rgb(0, 0, 0)
        setShadowLayer(1f, 0f, 1f, Color.BLACK)
    }


    private fun getLayoutBitmap(resources: Resources, resourceId: Int, scaleToSize: Int? = null): Bitmap {

        return BitmapFactory.decodeResource(resources, resourceId)
        /*var bitmap = BitmapFactory.decodeResource(resources, resourceId)
        scaleToSize?.let {
            bitmap = Bitmap.createScaledBitmap(bitmap, scaleToSize, scaleToSize, true)
        }
        return bitmap*/
    }

    private fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
        // Raw height and width of image
        val (height: Int, width: Int) = options.run { outHeight to outWidth }
        var inSampleSize = 1

        Log.d(TAG, "reqHeight: ${reqHeight} | reqWidth: ${reqWidth}")
        if (height > reqHeight || width > reqWidth) {

            val halfHeight: Int = height / 2
            val halfWidth: Int = width / 2

            // Calculate the largest inSampleSize value that is a power of 2 and keeps both
            // height and width larger than the requested height and width.
            Log.d(TAG, "halfHeight: ${halfHeight} | halfWidth: ${halfWidth} | inSampleSize: ${inSampleSize}")
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                Log.d(TAG, "halfHeight: ${halfHeight} | halfWidth: ${halfWidth} | inSampleSize: ${inSampleSize}")
                Log.d(TAG, "reqHeight: ${reqHeight} | reqWidth: ${reqWidth} | inSampleSize: ${inSampleSize}")
                inSampleSize *= 2
            }
        }

        return inSampleSize
    }

    private fun decodeSampledBitmapFromResource(
        res: Resources,
        resId: Int,
        reqWidth: Int,
        reqHeight: Int
    ): Bitmap {
        // First decode with inJustDecodeBounds=true to check dimensions
        return BitmapFactory.Options().run {
            inJustDecodeBounds = true
            BitmapFactory.decodeResource(res, resId, this)

            // Calculate inSampleSize
            inSampleSize = 1 //calculateInSampleSize(this, reqWidth, reqHeight)

            // Decode bitmap with inSampleSize set
            inJustDecodeBounds = false

            BitmapFactory.decodeResource(res, resId, this)
        }
    }

    private fun decodeSampledBitmapFromFile(
       imageFileUri: Uri,
        reqWidth: Int,
        reqHeight: Int
    ): Bitmap {
        // First decode with inJustDecodeBounds=true to check dimensions
        return BitmapFactory.Options().run {
            inJustDecodeBounds = true
            BitmapFactory.decodeFile(imageFileUri.path, this)

            // Calculate inSampleSize
            inSampleSize = 1 //calculateInSampleSize(this, reqWidth, reqHeight)

            // Decode bitmap with inSampleSize set
            inJustDecodeBounds = false

            BitmapFactory.decodeFile(imageFileUri.path, this)
        }
    }


    fun donationBitmap(streamWidth: Int, streamHeight: Int): Bitmap {
        val newImageWidth = streamWidth * donation.platform.widthPer
        val newImageHeight = streamHeight * donation.platform.heightPer

        val resources = context.resources
        var donationBitmap = donation.imageResource?.let { decodeSampledBitmapFromFile(donation.imageResource, newImageWidth.toInt(), newImageHeight.toInt()) } ?: decodeSampledBitmapFromResource(resources, R.drawable.donation_asset, newImageWidth.toInt(), newImageHeight.toInt()) //getLayoutBitmap(resources, donation.imageResourceId)
        /*  var donationBitmap =if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
             ImageDecoder.decodeBitmap(
                 ImageDecoder.createSource(
                     context.contentResolver,
                     donation.imageResource
                 )
             )
         } else {
             MediaStore.Images.Media.getBitmap(context.contentResolver, donation.imageResource)
         }*/
        Log.d("DonationEffect", "image width: ${donationBitmap.width} | image height: ${donationBitmap.height}")
        donationBitmap = donationBitmap.scale(newImageWidth.toInt(), newImageHeight.toInt())
        Log.d("DonationEffect", "image width after scale: ${donationBitmap.width} | image height after scale: ${donationBitmap.height}")

        var bitmapConfig = donationBitmap.config
        // set default bitmap config if none
        if (bitmapConfig == null) {
            bitmapConfig = Bitmap.Config.ARGB_8888
        }
        // resource bitmaps are immutable,
        // so we need to convert it to mutable one
        donationBitmap = donationBitmap.copy(bitmapConfig, true)
        val canvas = Canvas(donationBitmap)
        val bounds = Rect()

        canvas.getClipBounds(bounds)
        val cHeight: Int = bounds.height()
        val cWidth: Int = bounds.width()

        val textRelation = sqrt((canvas.width * canvas.height).toDouble())/250
        //set text size
        Log.d("Donationeffect", "Text size ${donationBitmap.height * donation.platform.textPer} relation: $textRelation")

        if (donation.platform == DONATION_PLATFORM.TURNIP) {
            val strokePaint =
                getStrokeTextPaint((donationBitmap.height.toFloat() * donation.platform.textPer).toFloat())
            strokePaint.typeface = ResourcesCompat.getFont(context, donation.font.fontId)
            strokePaint.textAlign = Paint.Align.LEFT
//        paint.textSize = 2000F//(donationBitmap.height.toFloat() * TEXTSIZE_PER * textRelation).toFloat() //(donationBitmap.height * percentToHeight(donation.textSize))
            strokePaint.getTextBounds(donation.text, 0, donation.text.length, bounds)
            strokePaint.style = Paint.Style.STROKE
            strokePaint.strokeWidth = 1f
            val sX: Float = cWidth / 2f - bounds.width() / 2f - bounds.left
            val sY: Float = cHeight / 2f + bounds.height() / 2f - bounds.top
            canvas.drawText(donation.getEllipsizedText(), sX, sY, strokePaint)
        }

        //set Font
        val paint = getTextPaint((donationBitmap.height.toFloat() * donation.platform.textPer).toFloat())
        paint.typeface = ResourcesCompat.getFont(context, donation.font.fontId)
        paint.textAlign = Paint.Align.LEFT
//        paint.textSize = 2000F//(donationBitmap.height.toFloat() * TEXTSIZE_PER * textRelation).toFloat() //(donationBitmap.height * percentToHeight(donation.textSize))
        paint.getTextBounds(donation.text, 0, donation.text.length, bounds)
        val x: Float = cWidth / 2f - bounds.width() / 2f - bounds.left
        val y: Float = cHeight / 2f + bounds.height() / 2f - bounds.top
        canvas.drawText(donation.getEllipsizedText(), x, y, paint)

        return donationBitmap
    }

}

data class DonationEffect(
    val imageResource: Uri?,
    val font: Font,
    val text: String,
    val textSize: Float,
    val textColor: Int,
    val x: Float,
    val y: Float,
    val platform: DONATION_PLATFORM
) {
    fun getEllipsizedText(): String{
        var result = text
        if (text.length > 28) { // 28 is the most optimal character limit to fit in donation image
            val diff = text.length - 28
            val regex = "(.*) just donated .*".toRegex()
            var name = regex.find(text)?.groupValues?.get(1)
            name?.let {
                val nameLength = it.length
                var removeChars = nameLength - (diff + 3)
                if (removeChars <= 0)
                    removeChars = 1
                val ellipsized = it.substring(0, removeChars)
               result = result.replace(it, "$ellipsized...")
            }
        }

        if(result.length > 28)
            result = result.substring(0, result.length - ((result.length - 28)+3))+"..."

        return result
    }
}