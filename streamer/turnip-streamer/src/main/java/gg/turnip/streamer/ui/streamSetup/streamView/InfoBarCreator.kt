package gg.turnip.streamer.ui.streamSetup.streamView

import android.app.Activity
import android.content.Context
import android.content.res.Resources
import android.graphics.*
import android.util.DisplayMetrics
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.updatePadding
import gg.turnip.streamer.R
import kotlinx.android.synthetic.main.infobar_widget_layout.view.*


object InfoBarBitmapPool {
    @JvmField
    var bitmap: Bitmap? = null
}

data class InfoBarCreator(val infoBarList: List<InfoBar>)

fun getBitmapFromView(context: Context, view: View, infoBar: InfoBar?): Bitmap? {
    fun showView(view: View, textView: TextView, text: String?, infoBarType: InfoBarType) {
        view.visibility = View.GONE
        textView.text = ""

        text?.let {
            view.visibility = View.VISIBLE
            textView.text = it
        }

        when(infoBarType) {
            InfoBarType.TYPE1, InfoBarType.TYPE2 -> textView.setTextColor(Color.WHITE)
            InfoBarType.TYPE3 -> textView.setTextColor(Color.BLACK)
        }
    }

    fun padding(sizeInDp: Int): Int {
        val scale: Float = context.resources.displayMetrics.density
        return (sizeInDp*scale + 0.5f).toInt()
    }
    infoBar?.let {
        when (it.type) {
            InfoBarType.TYPE1 -> {
                view.updatePadding(top = padding(12), bottom = padding(6))
                view.background = context.getDrawable(R.drawable.infobar_type1_bg)
                view.rupee_icon.background = context.getDrawable(R.drawable.infobar_type1_ruppee_logo)
                view.instagram_icon.background = context.getDrawable(R.drawable.infobar_type1_instagram_logo)
                view.facebook_icon.background = context.getDrawable(R.drawable.infobar_type1_facebook_logo)
                view.twitter_icon.background = context.getDrawable(R.drawable.infobar_type1_twitter_logo)
                view.upi_icon.background = context.getDrawable(R.drawable.infobar_type1_upi_logo)
            }
            InfoBarType.TYPE2 -> {
                view.updatePadding(top = padding(9), bottom = padding(12))
                view.background = context.getDrawable(R.drawable.infobar_type2_bg)
                view.rupee_icon.background = context.getDrawable(R.drawable.infobar_type2_rupee_logo)
                view.instagram_icon.background = context.getDrawable(R.drawable.infobar_type2_instagram_logo)
                view.facebook_icon.background = context.getDrawable(R.drawable.infobar_type2_facebook_logo)
                view.twitter_icon.background = context.getDrawable(R.drawable.infobar_type2_twitter_logo)
                view.upi_icon.background = context.getDrawable(R.drawable.infobar_type2_upi_logo)
            }
            InfoBarType.TYPE3 ->{
                view.updatePadding(top = padding(9), bottom = padding(9))
                view.background = context.getDrawable(R.drawable.infobar_type3_bg)
                view.rupee_icon.background = context.getDrawable(R.drawable.infobar_type3_rupee_logo)
                view.instagram_icon.background = context.getDrawable(R.drawable.infobar_type3_instagram_logo)
                view.facebook_icon.background = context.getDrawable(R.drawable.infobar_type3_facebook_logo)
                view.twitter_icon.background = context.getDrawable(R.drawable.infobar_type3_twitter_logo)
                view.upi_icon.background = context.getDrawable(R.drawable.infobar_type3_upi_logo)
            }
        }
        it.userInfoList.forEach { userInfo ->
            when (userInfo.type) {
                UserInfoType.PAYMENT -> {
                    showView(view.rupee, (view.rupee_text as TextView), userInfo.text.line1.text, it.type)
                }
                UserInfoType.FACEBOOK -> {
                    showView(
                        view.facebook,
                        (view.facebook_text as TextView),
                        userInfo.text.line1.text,
                        it.type
                    )
                }
                UserInfoType.TWITTER -> {
                    showView(
                        view.twitter,
                        (view.twitter_text as TextView),
                        userInfo.text.line1.text,
                        it.type
                    )
                }
                UserInfoType.INSTAGRAM -> {
                    showView(
                        view.instagram,
                        (view.instagram_text as TextView),
                        userInfo.text.line1.text,
                        it.type
                    )
                }
                UserInfoType.UPI -> {
                    showView(
                        view.upi,
                        (view.upi_text as TextView),
                        userInfo.text.line1.text,
                        it.type
                    )
                }
            }

        }
    }

    /*view.measure(
        MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED),
        MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
    )
    view.layout(0, 0, view.measuredWidth, view.measuredHeight)

    val bitmap = Bitmap.createBitmap(
        view.measuredWidth,
        view.measuredHeight, Bitmap.Config.ARGB_8888
    )

    val canvas = Canvas(bitmap)
    view.draw(canvas)*/
    return null
}

fun viewToBitmap(context: Context,view: View): Bitmap {
    /*view.measure(
        MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED),
        MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
    )
    view.layout(0, 0, view.measuredWidth, view.measuredHeight)*/

    val dm = context.resources.displayMetrics;
    view.measure(View.MeasureSpec.makeMeasureSpec(dm.widthPixels,
        View.MeasureSpec.EXACTLY),
        View.MeasureSpec.UNSPECIFIED)
    view.layout(0, 0, view.measuredWidth, view.measuredHeight);
    val bitmap = Bitmap.createBitmap(
        view.measuredWidth,
        view.measuredHeight, Bitmap.Config.ARGB_8888
    )

    val canvas = Canvas(bitmap)
    view.draw(canvas)
    return bitmap
}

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
            InfoBarType.TYPE1 -> R.drawable.infobar_type1_bg
            InfoBarType.TYPE2 -> R.drawable.infobar_type2_bg
            InfoBarType.TYPE3 -> R.drawable.infobar_type3_bg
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
            UserInfoType.PAYMENT -> R.drawable.infobar_type1_ruppee_logo
            UserInfoType.FACEBOOK -> R.drawable.infobar_type1_facebook_logo
            UserInfoType.TWITTER -> R.drawable.infobar_type1_twitter_logo
            UserInfoType.INSTAGRAM -> R.drawable.infobar_type1_twitter_logo
            UserInfoType.UPI -> R.drawable.infobar_type1_upi_logo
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
    EXO_BOLD("space_bold", R.font.space_bold)
}