package gg.turnip.streamer.utils

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.TypedValue
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.browser.customtabs.CustomTabsIntent
import androidx.fragment.app.FragmentActivity
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.streamer.BuildConfig
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamerError.ErrorParam
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamerError.StreamerErrorBottomSheet
import gg.turnip.streamer.ui.user.EmailParam
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.Response


object Config {

    fun showToast(
        message: String,
        context: Context
    ) {
        GlobalScope.launch(Dispatchers.Main) {
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }

    fun <T : Any> logResponse(response: Response<T>) {
        if (response.code() == 200) {
            logApiResponseStatusSuccess(response.raw().request().url().toString(),response.raw().sentRequestAtMillis(),response.raw().receivedResponseAtMillis(), response.code())
        } else {
            logApiResponseStatusError(response.message(),response.raw().request().url().toString(),response.raw().sentRequestAtMillis(),response.raw().receivedResponseAtMillis(), response.code())
        }
    }

    private fun logApiResponseStatusError(
        message: String,
        api: String? = null,
        startTime: Long,
        endTime: Long,
        responseCode : Int) {
        val data = JSONObject().put("error_message", message)
            .put("request_time", startTime)
            .put("duration" , (endTime-startTime))
            .put("response_code" , responseCode)
        api?.let {
            data.put("url", it)
        }
        AnalyticsApiImpl.mixpanelLogger.track("api_call", data)
    }

    private fun logApiResponseStatusSuccess(
        api: String? = null,
        startTime: Long,
        endTime: Long,
        responseCode : Int) {
        val data = JSONObject()
            .put("request_time", startTime)
            .put("duration" , (endTime-startTime))
            .put("response_code" , responseCode)
        api?.let {
            data.put("url", it)
        }
        AnalyticsApiImpl.mixpanelLogger.track("api_call", data)
    }

    fun changeDPtoPixels(dp: Float, context: Context) = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP, dp, context.resources.displayMetrics
    ).toInt()

    fun showCustomToastWithView(view: View, context: Context){
        val toast = Toast(context)
        toast.duration = Toast.LENGTH_SHORT
        toast.setGravity(Gravity.BOTTOM, 0, 200)
        toast.view = view //setting the view of custom toast layout

        toast.show()
    }
    fun showCustomToastWhileStreaming(message: String, context: Context) {
        val isPortrait =
            context.resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT
        GlobalScope.launch(Dispatchers.Main) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {

                val layoutInflater =
                    LayoutInflater.from(context)
                        .inflate(
                            if (isPortrait) R.layout.custom_toast_while_streaming_portrait else R.layout.custom_toast_while_streaming,
                            null
                        ) as RelativeLayout
                (layoutInflater.findViewById<TextView>(R.id.toastText)).text = message
                val toast = Toast(context)
                toast.duration = Toast.LENGTH_SHORT
                toast.setGravity(Gravity.TOP or Gravity.HORIZONTAL_GRAVITY_MASK, 0, 0)
                toast.view = layoutInflater //setting the view of custom toast layout
                toast.show()
            } else {
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun showErrorBottomSheet(error: ErrorParam, activity: FragmentActivity) {
        if (!activity.isFinishing) {
            GlobalScope.launch(Dispatchers.Main) {
                Handler().postDelayed(
                    {
                        val dialog =
                            StreamerErrorBottomSheet.newInstance(error)
                        dialog.show(activity.supportFragmentManager, dialog.tag)
                    }, 500
                )

            }
        }
    }

    fun showErrorBottomSheetWithCallback(error: ErrorParam, activity: FragmentActivity, actionButtonOnClickListener:() -> Unit) {
        if (!activity.isFinishing) {
            GlobalScope.launch(Dispatchers.Main) {
                Handler().postDelayed(
                        {
                            val dialog =
                                    StreamerErrorBottomSheet.newInstanceWithCallback(error,actionButtonOnClickListener)
                            dialog.show(activity.supportFragmentManager, dialog.tag)
                        }, 500
                )
            }
        }
    }

    fun doVibrate(context: Context) {
        val v = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) v.vibrate(
            VibrationEffect.createOneShot(
                100,
                VibrationEffect.EFFECT_TICK
            )
        ) else v.vibrate(100)

    }

    fun sendEmail(activity: FragmentActivity, emailParam: EmailParam) {
        val emailIntent = Intent(
            Intent.ACTION_SENDTO, Uri.fromParts(
                "mailto", emailParam.address, null
            )
        )
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, emailParam.subject)
        emailIntent.putExtra(Intent.EXTRA_TEXT, emailParam.body)
        if (emailIntent.resolveActivity(activity.packageManager) != null) {
            activity.startActivity(Intent.createChooser(emailIntent, emailParam.subject + "..."))
        }
    }

    fun openLink(activity: FragmentActivity, link: String) {
        val linkIntent = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse(link)
        }
        activity.startActivity(linkIntent)
    }


    fun openChromeCustomTab(activity: FragmentActivity, uri: Uri) {
        val builder = CustomTabsIntent.Builder()
        val customTabsIntent = builder.build()!!
        customTabsIntent.intent.data = uri

        customTabsIntent.launchUrl(
            activity, uri
        )
    }

    fun getVersion(activity: FragmentActivity): String {
        try {
            val pInfo: PackageInfo = activity.packageManager.getPackageInfo(activity.packageName, 0)
            return "v ${pInfo.versionName}"
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
        }
        return ""
    }

    fun getVersion(activity: Context): String {
        try {
            val pInfo: PackageInfo = activity.packageManager.getPackageInfo(activity.packageName, 0)
            return "v ${pInfo.versionName}"
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
        }
        return ""
    }


    fun getBitmapFromDrawable(drawable: Drawable): Bitmap {
        val bmp = Bitmap.createBitmap(
            drawable.intrinsicWidth,
            drawable.intrinsicHeight,
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bmp)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bmp
    }

    fun getCroppedBitmap(bitmap: Bitmap): Bitmap? {
        val output = Bitmap.createBitmap(
            bitmap.width,
            bitmap.height, Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(output)
        val color = -0xbdbdbe
        val paint = Paint()
        val rect = Rect(0, 0, bitmap.width, bitmap.height)
        paint.isAntiAlias = true
        canvas.drawARGB(0, 0, 0, 0)
        paint.color = color
        // canvas.drawRoundRect(rectF, roundPx, roundPx, paint);
        canvas.drawCircle(
            (bitmap.width / 2).toFloat(), (bitmap.height / 2).toFloat(),
            (bitmap.width / 2).toFloat(), paint
        )
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        canvas.drawBitmap(bitmap, rect, rect, paint)
        //Bitmap _bmp = Bitmap.createScaledBitmap(output, 60, 60, false);
        //return _bmp;
        return output
    }

    fun getURL(api: API): String {
        val debug = BuildConfig.DEBUG && false
         return when(api) {
            API.YT_LOGIN -> if(debug) "https://accounts.google.com/o/oauth2/v2/auth?access_type=offline&scope=https%3A%2F%2Fwww.googleapis.com%2Fauth%2Fyoutube%20https%3A%2F%2Fwww.googleapis.com%2Fauth%2Fuserinfo.email%20https%3A%2F%2Fwww.googleapis.com%2Fauth%2Fuserinfo.profile&response_type=code&client_id=980128397010-p88ejh3u65bv4qs7gcqelp04024ve1p9.apps.googleusercontent.com&redirect_uri=https%3A%2F%2Ffortnite.turnip.gg%2Fapi%2Fv1%2Foauth%2Fredirect%2Fgoogle&prompt=consent" else
                "https://accounts.google.com/o/oauth2/v2/auth?access_type=offline&scope=https%3A%2F%2Fwww.googleapis.com%2Fauth%2Fyoutube%20https%3A%2F%2Fwww.googleapis.com%2Fauth%2Fuserinfo.email%20https%3A%2F%2Fwww.googleapis.com%2Fauth%2Fuserinfo.profile&response_type=code&client_id=980128397010-p88ejh3u65bv4qs7gcqelp04024ve1p9.apps.googleusercontent.com&redirect_uri=https%3A%2F%2Fasphalt.turnip.gg%2Fapi%2Fv1%2Foauth%2Fredirect%2Fgoogle&prompt=consent"
            API.TWITCH_LOGIN -> if(debug) "https://id.twitch.tv/oauth2/authorize?client_id=eell16ys90q2oaiwjdiwvp7k5onmws&redirect_uri=https://fortnite.turnip.gg/api/v1/oauth/redirect/twitch&response_type=code&scope=channel:read:stream_key%20user:read:email%20chat:read%20chat:edit%20channel:manage:broadcast&force_verify=true" else
            "https://id.twitch.tv/oauth2/authorize?client_id=eell16ys90q2oaiwjdiwvp7k5onmws&redirect_uri=https://asphalt.turnip.gg/api/v1/oauth/redirect/twitch&response_type=code&scope=channel:read:stream_key%20user:read:email%20chat:read%20chat:edit%20channel:manage:broadcast&force_verify=true"

            API.TURNIP_BASE -> if (debug) "https://fortnite.turnip.gg/" else "https://asphalt.turnip.gg"
        }
    }

    sealed class API {
        object YT_LOGIN : API()
        object TWITCH_LOGIN : API()
        object TURNIP_BASE : API()
    }
}