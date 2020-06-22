package gg.turnip.streamer.ui.streamSetup.streamView

import android.content.Context
import android.content.res.Resources
import android.graphics.*
import androidx.core.content.res.ResourcesCompat
import gg.turnip.streamer.R

object InfoBarBitmapPool {
    var bitmap: Bitmap? = null
}

data class InfoBarCreator(val infoBarList: List<InfoBar>)

data class InfoBar(
    val backgroundUrl: String,
    val width: Float,
    val height: Float,
    val userInfoList: List<UserInfo>,
    val type: InfoBarType
) {
    private fun percentToWidth(value: Float): Float = value / width
    private fun percentToHeight(value: Float): Float = value / height

    private fun getDrawable(resources: Resources): Bitmap {
        val resId = when (type) {
            InfoBarType.TYPE1 -> R.drawable.type1_infobar
            InfoBarType.TYPE2 -> R.drawable.type1_infobar
            InfoBarType.TYPE3 -> R.drawable.type1_infobar
        }
        return BitmapFactory.decodeResource(resources, resId)
    }

    fun getBitmap(context: Context): Bitmap {
        val resources: Resources = context.resources
        var bitmap = getDrawable(resources)

        var bitmapConfig = bitmap.config
        // set default bitmap config if none
        if (bitmapConfig == null) {
            bitmapConfig = Bitmap.Config.ARGB_8888
        }
        // resource bitmaps are imutable,
        // so we need to convert it to mutable one
        bitmap = bitmap.copy(bitmapConfig, true)
        val canvas = Canvas(bitmap)
        val bounds = Rect()

        fun drawOnCanvas(
            userInfo: UserInfo
        ) {
            fun drawLine(line: Line) {
                line.text?.let { text ->
                    val paint: Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.rgb(255, 255, 255)
                        textSize = (bitmap.height * percentToHeight(line.size))
                        setShadowLayer(1f, 0f, 1f, Color.WHITE)
                        typeface = ResourcesCompat.getFont(context, line.font.fontId)
                    }
//                    //set text size
//                    paint.textSize = (bitmap.height * percentToHeight(line.size))
//                    //set Font
//                    paint.typeface = ResourcesCompat.getFont(context, line.font.fontId)
                    val lineText = text
                    paint.getTextBounds(lineText, 0, lineText.length, bounds)
                    canvas.drawText(
                        text,
                        bitmap.width * percentToWidth(line.x).toFloat(),
                        bounds.height() + (bitmap.height * percentToHeight(line.y)),
                        paint
                    )
                }
            }
            userInfo.let {
                it.text.line1?.let { line -> drawLine(line) }

                it.text.line2?.let { line -> drawLine(line) }

                it.logo.let { logo ->
                    canvas.drawBitmap(
                        it.getDrawable(resources, (bitmap.height * percentToHeight(logo.height)).toInt()),
                        bitmap.width * percentToWidth(logo.x),
                        (bitmap.height * percentToHeight(logo.y)),
                        null
                    )
                }
            }
        }

        userInfoList.forEach {
            drawOnCanvas(it)
        }
        return bitmap
    }
}

enum class InfoBarType {
    TYPE1,
    TYPE2,
    TYPE3
}

data class UserInfo(val logo: Logo, val text: Text, val type: UserInfoType) {
    fun getDrawable(resources: Resources, scaleToSize: Int? = null): Bitmap {
        val resId = when (type) {
            UserInfoType.PAYMENT -> R.drawable.rupee_logo
            UserInfoType.FACEBOOK -> R.drawable.facebook_logo
            UserInfoType.TWITTER -> R.drawable.twitter_logo
            UserInfoType.INSTAGRAM -> R.drawable.insta_logo
            UserInfoType.UPI -> R.drawable.upi_logo
        }
        var bitmap = BitmapFactory.decodeResource(resources, resId)
        scaleToSize?.let {
            bitmap = Bitmap.createScaledBitmap(bitmap, scaleToSize, scaleToSize, true)
        }
        return bitmap
    }
}

enum class UserInfoType {
    PAYMENT,
    FACEBOOK,
    TWITTER,
    INSTAGRAM,
    UPI
}

data class Logo(
    val logoUrl: String,
    val width: Float,
    val height: Float,
    val x: Float,
    val y: Float
)

data class Text(val line1: Line , val line2: Line? = null)
data class Line(var text: String?, val size: Float, val x: Float, val y: Float, val font: Font)
enum class Font(val type: String, val fontId: Int) {
    EXO_BOLD("exo_bold", R.font.exo_bold)
}