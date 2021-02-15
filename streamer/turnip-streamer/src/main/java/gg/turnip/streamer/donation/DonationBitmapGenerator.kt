package gg.turnip.streamer.donation

import android.content.Context
import android.content.res.Resources
import android.graphics.*
import androidx.core.content.res.ResourcesCompat
import gg.turnip.streamer.ui.streamSetup.streamView.*

/**TODO:
 * 1) Get Donation Bitmap scaled to current screen/stream resolution
 * 2) Draw bitmap to canvas
 * 3) Calculate x, y axis for text based on scale size
 * 4) Set Text font
 * 5) Draw text on canvas at specific x,y axis
 * 6) Convert Canvas to Bitmap [Technically Donation bitmap is returned]
 */

class DonationBitmapGenerator(val context: Context, val donation: DonationEffect) {
    private val donationImage = BitmapFactory.decodeResource(
        context.resources,
        donation.imageResourceId
    )

    private fun percentToWidth(value: Float): Float = value / donationImage.width
    private fun percentToHeight(value: Float): Float = value / donationImage.height

    private val paint: Paint
        get() = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            //TODO: keep text size dynamic
            color = Color.rgb(255, 255, 255)
            setShadowLayer(1f, 0f, 1f, Color.WHITE)
        }


    private fun getLayoutBitmap(resources: Resources, resourceId: Int, scaleToSize: Int? = null): Bitmap {

        return BitmapFactory.decodeResource(resources, resourceId)
        /*var bitmap = BitmapFactory.decodeResource(resources, resourceId)
        scaleToSize?.let {
            bitmap = Bitmap.createScaledBitmap(bitmap, scaleToSize, scaleToSize, true)
        }
        return bitmap*/
    }

    fun donationBitmap(): Bitmap {
        val resources = context.resources
        var donationBitmap = getLayoutBitmap(resources, donation.imageResourceId)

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
        //set text size
        paint.textSize = (donationBitmap.height * percentToHeight(donation.textSize))
        //set Font
        paint.typeface = ResourcesCompat.getFont(context, donation.font.fontId)
        paint.textAlign = Paint.Align.LEFT
        paint.getTextBounds(donation.text, 0, donation.text.length, bounds)
        val x: Float = cWidth / 2f - bounds.width() / 2f - bounds.left
        val y: Float = cHeight / 2f + bounds.height() / 2f - bounds.bottom
        canvas.drawText(donation.text, x, y, paint)


        /*//set text size
        paint.textSize = (donationBitmap.height * percentToHeight(donation.textSize))
        //set Font
        paint.typeface = ResourcesCompat.getFont(context, donation.font.fontId)
        val lineText = donation.text
        paint.getTextBounds(lineText, 0, lineText.length, bounds)
        canvas.drawText(
            donation.text,
            donationBitmap.width * percentToWidth(donation.x).toFloat(),
            bounds.height() + (donationBitmap.height * percentToHeight(donation.y)),
            paint
        )
*/
        return donationBitmap
    }

}

data class DonationEffect(
    val imageResourceId: Int,
    val font: Font,
    val text: String,
    val textSize: Float,
    val textColor: Int,
    val x: Float,
    val y: Float
)