package gg.turnip.streamer.ui.streamSetup.streamView

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ImageDecoder
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.provider.MediaStore
import android.util.Log
import android.util.TypedValue
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.updatePadding
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.Key
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.load.resource.gif.GifDrawable
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.bumptech.glide.signature.ObjectKey
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.R
import gg.turnip.streamer.utils.ImageUtil
import kotlinx.android.synthetic.main.infobar_widget_layout.view.*
import kotlin.math.max


enum class OverlayBannerType(val value: Int) {
    ADD_NEW_OVERLAY(1),
    CUSTOM_BANNER(2),
    INFO_BAR_BANNER(3)
}


object InfoBarBitmapPool {
    @JvmField
    var bitmap: Bitmap? = null

    @JvmField
    var overlayType: OverlayBannerType? = null
}

data class InfoBarElementDimens(val textSize: Float, val logoSize: Float, val maxWidth: Float)
enum class InfoBarResolutionCategory(val pixel: Float) {
    RES_2560(2560f),
    RES_1920(1920f)
}

fun setBitmapToViewFromURI(context: Context, view: View, imageUri: String): Bitmap? {

    val imageUri: Uri = Uri.parse(imageUri)
    var resultingBitmap : BitmapDrawable? = null
    try {
        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, imageUri))
        } else {
            MediaStore.Images.Media.getBitmap(context.contentResolver, imageUri)
        }
        val screenWidth = context.resources.displayMetrics.widthPixels

        resultingBitmap = ImageUtil.scaleKeepingAspect(
            view.resources,
            bitmap,
            screenWidth
        )
        view.overlay_banner_background.setImageDrawable(
            resultingBitmap
        )

        view.background = null
        view.rupee.visibility = View.GONE
        view.instagram.visibility = View.GONE
        view.twitter.visibility = View.GONE
        view.facebook.visibility = View.GONE
        view.upi.visibility = View.GONE
    } catch (e: Exception) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)?.logException(e)
        gg.turnip.streamer.utils.Log.d("Exception while reading image", e.message)
    }
        return resultingBitmap?.bitmap
}

fun setBitmapToViewFromCustomURI(context: Context, view: View, imageUri: String): Bitmap? {

    val imageUri: Uri = Uri.parse(imageUri)
    var resultingBitmap : BitmapDrawable? = null
    try {
        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, imageUri))
        } else {
            MediaStore.Images.Media.getBitmap(context.contentResolver, imageUri)
        }
        val screenWidth = context.resources.displayMetrics.widthPixels

        resultingBitmap = ImageUtil.scaleKeepingAspect(
            view.resources,
            bitmap,
            screenWidth
        )
        Glide.with(context).asGif().load(imageUri).signature(ObjectKey(System.currentTimeMillis()))
            .listener(object :
            RequestListener<GifDrawable> {
            override fun onLoadFailed(
                e: GlideException?,
                model: Any?,
                target: Target<GifDrawable>?,
                isFirstResource: Boolean
            ): Boolean {
                Handler().post {
                    Glide.with(context).load(imageUri).signature(ObjectKey(System.currentTimeMillis()))
                        .into(view.overlay_banner_background)
                }
                return false
            }

            override fun onResourceReady(
                resource: GifDrawable?,
                model: Any?,
                target: Target<GifDrawable>?,
                dataSource: DataSource?,
                isFirstResource: Boolean
            ): Boolean {
                return false
            }
        }).into(view.overlay_banner_background)

        view.background = null
        view.rupee.visibility = View.GONE
        view.instagram.visibility = View.GONE
        view.twitter.visibility = View.GONE
        view.facebook.visibility = View.GONE
        view.upi.visibility = View.GONE
    } catch (e: Exception) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)?.logException(e)
        gg.turnip.streamer.utils.Log.d("Exception while reading image", e.message)
    }
    return resultingBitmap?.bitmap
}

fun setBitmapToViewFromCustomURIForURL(context: Context, view: View, url: String): Bitmap? {

    var resultingBitmap : BitmapDrawable? = null
    try {
        Glide.with(context).load(url).into(view.overlay_banner_background)
        view.background = null
        view.rupee.visibility = View.GONE
        view.instagram.visibility = View.GONE
        view.twitter.visibility = View.GONE
        view.facebook.visibility = View.GONE
        view.upi.visibility = View.GONE
    } catch (e: Exception) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)?.logException(e)
    }
    return resultingBitmap?.bitmap
}

fun setBitmapToView(context: Context, view: View, infoBar: InfoBar?) {

    view.overlay_banner_background.setImageDrawable(null)
    fun getCurrentInfoBarResCategory(): InfoBarResolutionCategory {
        var category = InfoBarResolutionCategory.RES_2560
        val higherPixel = max(
            context.resources.displayMetrics.widthPixels,
            context.resources.displayMetrics.heightPixels
        )
        if (higherPixel < InfoBarResolutionCategory.RES_2560.pixel) {
            category = InfoBarResolutionCategory.RES_1920
        }
        return category
    }

    val infoBarDimens = mapOf<InfoBarResolutionCategory, Map<UserInfoType, InfoBarElementDimens>>(
        InfoBarResolutionCategory.RES_2560 to mapOf<UserInfoType, InfoBarElementDimens>(
            UserInfoType.PAYMENT to InfoBarElementDimens(
                context.resources.getDimension(R.dimen.text_size_2560),
                context.resources.getDimension(R.dimen.logo_size_2560),
                context.resources.getDimension(R.dimen.payment_max_width_2560)
            ),
            UserInfoType.INSTAGRAM to InfoBarElementDimens(
                context.resources.getDimension(R.dimen.text_size_2560),
                context.resources.getDimension(R.dimen.logo_size_2560),
                context.resources.getDimension(R.dimen.instagram_max_width_2560)
            ),
            UserInfoType.FACEBOOK to InfoBarElementDimens(
                context.resources.getDimension(R.dimen.text_size_2560),
                context.resources.getDimension(R.dimen.logo_size_2560),
                context.resources.getDimension(R.dimen.facebook_max_width_1920)
            ),
            UserInfoType.TWITTER to InfoBarElementDimens(
                context.resources.getDimension(R.dimen.text_size_2560),
                context.resources.getDimension(R.dimen.logo_size_2560),
                context.resources.getDimension(R.dimen.twitter_max_width_1920)
            ),
            UserInfoType.UPI to InfoBarElementDimens(
                context.resources.getDimension(R.dimen.text_size_2560),
                context.resources.getDimension(R.dimen.logo_size_2560),
                context.resources.getDimension(R.dimen.upi_max_width_1920)
            )
        ),

        InfoBarResolutionCategory.RES_1920 to mapOf<UserInfoType, InfoBarElementDimens>(
            UserInfoType.PAYMENT to InfoBarElementDimens(
                context.resources.getDimension(R.dimen.text_size_1920),
                context.resources.getDimension(R.dimen.logo_size_1920),
                context.resources.getDimension(R.dimen.payment_max_width_1920)
            ),
            UserInfoType.INSTAGRAM to InfoBarElementDimens(
                context.resources.getDimension(R.dimen.text_size_1920),
                context.resources.getDimension(R.dimen.logo_size_1920),
                context.resources.getDimension(R.dimen.instagram_max_width_1920)
            ),
            UserInfoType.FACEBOOK to InfoBarElementDimens(
                context.resources.getDimension(R.dimen.text_size_1920),
                context.resources.getDimension(R.dimen.logo_size_1920),
                context.resources.getDimension(R.dimen.facebook_max_width_1920)
            ),
            UserInfoType.TWITTER to InfoBarElementDimens(
                context.resources.getDimension(R.dimen.text_size_1920),
                context.resources.getDimension(R.dimen.logo_size_1920),
                context.resources.getDimension(R.dimen.twitter_max_width_1920)
            ),
            UserInfoType.UPI to InfoBarElementDimens(
                context.resources.getDimension(R.dimen.text_size_1920),
                context.resources.getDimension(R.dimen.logo_size_1920),
                context.resources.getDimension(R.dimen.upi_max_width_1920)
            )
        )
    )


    fun showView(
        view: View,
        textView: TextView,
        text: String?,
        infoBarType: InfoBarType,
        dimen: InfoBarElementDimens
    ) {
        view.visibility = View.GONE
        textView.text = ""
        textView.setTextSize(TypedValue.COMPLEX_UNIT_PX, dimen.textSize)
//      textView.maxWidth = dimen.maxWidth.toInt()

        text?.let {
            view.visibility = View.VISIBLE
            textView.text = it
        }

        when (infoBarType) {
            InfoBarType.TYPE1, InfoBarType.TYPE2, InfoBarType.TYPE5, InfoBarType.TYPE6,InfoBarType.TYPE7,InfoBarType.TYPE8,InfoBarType.TYPE9,InfoBarType.TYPE10 -> textView.setTextColor(
                Color.WHITE
            )
            InfoBarType.TYPE3, InfoBarType.TYPE4 -> textView.setTextColor(Color.BLACK)
        }
    }

    fun View.setWidthAndHeight(width: Float, height: Float) {

        val parms: LinearLayout.LayoutParams = LinearLayout.LayoutParams(
            width.toInt(),
            height.toInt()
        )
        this.layoutParams = parms
    }

    fun padding(sizeInDp: Int): Int {
        val scale: Float = context.resources.displayMetrics.density
        return (sizeInDp * scale + 0.5f).toInt()
    }

    fun setImageViewSize(dimenMap: Map<UserInfoType, InfoBarElementDimens>?) {
        dimenMap?.get(UserInfoType.PAYMENT)?.let {
            view.rupee_icon.setWidthAndHeight(
                it.logoSize,
                it.logoSize
            )
        }
        dimenMap?.get(UserInfoType.INSTAGRAM)?.let {
            view.instagram_icon.setWidthAndHeight(
                it.logoSize,
                it.logoSize
            )
        }
        dimenMap?.get(UserInfoType.FACEBOOK)?.let {
            view.facebook_icon.setWidthAndHeight(
                it.logoSize,
                it.logoSize
            )
        }
        dimenMap?.get(UserInfoType.TWITTER)?.let {
            view.twitter_icon.setWidthAndHeight(
                it.logoSize,
                it.logoSize
            )
        }
        dimenMap?.get(UserInfoType.UPI)?.let {
            view.upi_icon.setWidthAndHeight(
                it.logoSize,
                it.logoSize
            )
        }
    }
    infoBar?.let {
        val dimenMap = infoBarDimens[getCurrentInfoBarResCategory()]
        setImageViewSize(dimenMap)

        when (it.type) {
            InfoBarType.TYPE1 -> {
                view.updatePadding(top = padding(12), bottom = padding(6))
                view.background = context.getDrawable(R.drawable.infobar_type1_bg)
                view.rupee_icon.background =
                    context.getDrawable(R.drawable.infobar_type1_ruppee_logo)
                view.instagram_icon.background =
                    context.getDrawable(R.drawable.infobar_type1_instagram_logo)
                view.facebook_icon.background =
                    context.getDrawable(R.drawable.infobar_type1_facebook_logo)
                view.twitter_icon.background =
                    context.getDrawable(R.drawable.infobar_type1_twitter_logo)
                view.upi_icon.background = context.getDrawable(R.drawable.infobar_type1_upi_logo)
            }
            InfoBarType.TYPE2 -> {
                view.updatePadding(top = padding(9), bottom = padding(12))
                view.background = context.getDrawable(R.drawable.infobar_type2_bg)
                view.rupee_icon.background =
                    context.getDrawable(R.drawable.infobar_type2_rupee_logo)
                view.instagram_icon.background =
                    context.getDrawable(R.drawable.infobar_type2_instagram_logo)
                view.facebook_icon.background =
                    context.getDrawable(R.drawable.infobar_type2_facebook_logo)
                view.twitter_icon.background =
                    context.getDrawable(R.drawable.infobar_type2_twitter_logo)
                view.upi_icon.background = context.getDrawable(R.drawable.infobar_type2_upi_logo)
            }
            InfoBarType.TYPE3 -> {
                view.updatePadding(top = padding(9), bottom = padding(9))
                view.background = context.getDrawable(R.drawable.infobar_type3_bg)
                view.rupee_icon.background =
                    context.getDrawable(R.drawable.infobar_type3_rupee_logo)
                view.instagram_icon.background =
                    context.getDrawable(R.drawable.infobar_type3_instagram_logo)
                view.facebook_icon.background =
                    context.getDrawable(R.drawable.infobar_type3_facebook_logo)
                view.twitter_icon.background =
                    context.getDrawable(R.drawable.infobar_type3_twitter_logo)
                view.upi_icon.background = context.getDrawable(R.drawable.infobar_type3_upi_logo)
            }
            InfoBarType.TYPE4 -> {
                view.updatePadding(top = padding(9), bottom = padding(9))
                view.background = ContextCompat.getDrawable(context, R.drawable.infobar_type4_bg)
                view.rupee_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type4_rupee_logo
                )
                view.instagram_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type4_instagram_logo
                )
                view.facebook_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type4_facebook_logo
                )
                view.twitter_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type4_twitter_logo
                )
                view.upi_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type4_upi_logo
                )
            }
            InfoBarType.TYPE5 -> {
                view.updatePadding(top = padding(9), bottom = padding(9))
                view.background = ContextCompat.getDrawable(context, R.drawable.infobar_type5_bg)
                view.rupee_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type5_rupee_logo
                )
                view.instagram_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type5_instagram_logo
                )
                view.facebook_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type5_facebook_logo
                )
                view.twitter_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type5_twitter_logo
                )
                view.upi_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type5_upi_logo
                )
            }
            InfoBarType.TYPE6 -> {
                view.updatePadding(top = padding(9), bottom = padding(9))
                view.background = ContextCompat.getDrawable(context, R.drawable.infobar_type6_bg)
                view.rupee_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type6_rupee_logo
                )
                view.instagram_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type6_instagram_logo
                )
                view.facebook_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type6_facebook_logo
                )
                view.twitter_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type6_twitter_logo
                )
                view.upi_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type6_upi_logo
                )
            }

            InfoBarType.TYPE7 -> {
                view.updatePadding(top = padding(9), bottom = padding(9))
                view.background = ContextCompat.getDrawable(context, R.drawable.infobar_type7_bg)
                view.rupee_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type7_rupee_logo
                )
                view.instagram_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type7_instagram_logo
                )
                view.facebook_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type7_facebook_logo
                )
                view.twitter_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type7_twitter_logo
                )
                view.upi_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type7_upi_logo
                )
            }

            InfoBarType.TYPE8 -> {
                view.updatePadding(top = padding(9), bottom = padding(9))
                view.background = ContextCompat.getDrawable(context, R.drawable.infobar_type8_bg)
                view.rupee_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type8_rupee_logo
                )
                view.instagram_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type8_instagram_logo
                )
                view.facebook_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type8_facebook_logo
                )
                view.twitter_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type8_twitter_logo
                )
                view.upi_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type8_upi_logo
                )
            }

            InfoBarType.TYPE9 -> {
                view.updatePadding(top = padding(9), bottom = padding(9))
                view.background = ContextCompat.getDrawable(context, R.drawable.infobar_type9_bg)
                view.rupee_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type9_rupee_logo
                )
                view.instagram_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type9_instagram_logo
                )
                view.facebook_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type9_facebook_logo
                )
                view.twitter_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type9_twitter_logo
                )
                view.upi_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type9_upi_logo
                )
            }

            InfoBarType.TYPE10 -> {
                view.updatePadding(top = padding(9), bottom = padding(9))
                view.background = ContextCompat.getDrawable(context, R.drawable.infobar_type10_bg)
                view.rupee_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type10_rupee_logo
                )
                view.instagram_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type10_instagram_logo
                )
                view.facebook_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type10_facebook_logo
                )
                view.twitter_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type10_twitter_logo
                )
                view.upi_icon.background = ContextCompat.getDrawable(
                    context,
                    R.drawable.ic_infobar_type10_upi_logo
                )
            }
        }
        it.userInfoList.forEach { userInfo ->
            when (userInfo.type) {
                UserInfoType.PAYMENT -> {
                    dimenMap?.get(UserInfoType.PAYMENT)?.let { dimen ->
                        showView(
                            view.rupee,
                            (view.rupee_text as TextView),
                            userInfo.text.line1.text,
                            it.type,
                            dimen
                        )
                    }
                }
                UserInfoType.FACEBOOK -> {
                    dimenMap?.get(UserInfoType.FACEBOOK)?.let { dimen ->
                        showView(
                            view.facebook,
                            (view.facebook_text as TextView),
                            userInfo.text.line1.text,
                            it.type,
                            dimen
                        )
                    }
                }
                UserInfoType.TWITTER -> {
                    dimenMap?.get(UserInfoType.TWITTER)?.let { dimen ->
                        showView(
                            view.twitter,
                            (view.twitter_text as TextView),
                            userInfo.text.line1.text,
                            it.type,
                            dimen
                        )
                    }
                }
                UserInfoType.INSTAGRAM -> {
                    dimenMap?.get(UserInfoType.INSTAGRAM)?.let { dimen ->
                        showView(
                            view.instagram,
                            (view.instagram_text as TextView),
                            userInfo.text.line1.text,
                            it.type,
                            dimen
                        )
                    }
                }
                UserInfoType.UPI -> {
                    dimenMap?.get(UserInfoType.UPI)?.let { dimen ->
                        showView(
                            view.upi,
                            (view.upi_text as TextView),
                            userInfo.text.line1.text,
                            it.type,
                            dimen
                        )
                    }
                }
            }

        }

        view.requestLayout()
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
}

fun viewToBitmap(context: Context, view: View): Bitmap {

    val dm = context.resources.displayMetrics;
    view.measure(
        View.MeasureSpec.makeMeasureSpec(
            dm.widthPixels,
            View.MeasureSpec.EXACTLY
        ),
        View.MeasureSpec.UNSPECIFIED
    )
    view.layout(0, 0, view.measuredWidth, view.measuredHeight)

    val bitmap = Bitmap.createBitmap(
        view.measuredWidth,
        view.measuredHeight, Bitmap.Config.ARGB_8888
    )

    val canvas = Canvas(bitmap)
    view.draw(canvas)
    Log.d(
        "CustomBanner",
        "Generated Bitmap to be stiched onto Canvas : width : ${bitmap.width}, height: ${bitmap.height}"
    )
    return bitmap
}

data class InfoBar(
    val backgroundUrl: String,
    val width: Float,
    val height: Float,
    val userInfoList: List<UserInfo>,
    val type: InfoBarType,
    val imageUri: String? = null
)

enum class InfoBarType {
    TYPE1,
    TYPE2,
    TYPE3,
    TYPE4,
    TYPE5,
    TYPE6,
    TYPE7,
    TYPE8,
    TYPE9,
    TYPE10
}

data class UserInfo(val logo: Logo, val text: Text, val type: UserInfoType)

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

data class Text(val line1: Line, val line2: Line? = null)
data class Line(var text: String?, val size: Float, val x: Float, val y: Float, val font: Font)
enum class Font(val type: String, val fontId: Int) {
    EXO_BOLD("space_bold", R.font.space_bold),
    RUBIK_MEDIUM("rubik_medium", R.font.rubik_regular),
    RUBIK_BOLD("rubik_bold", R.font.rubik_bold)
}