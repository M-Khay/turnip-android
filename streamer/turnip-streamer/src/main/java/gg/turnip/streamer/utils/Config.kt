package gg.turnip.streamer.utils

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.res.Resources.Theme
import android.graphics.*
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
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
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamerError.ErrorParam
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamerError.StreamerErrorBottomSheet
import gg.turnip.streamer.ui.user.EmailParam
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch


object Config {

    fun createBg(
        bgColor: Int,
        borderColor: Int,
        stroke: Int,
        radius: Float
    ): GradientDrawable {
        val shape = GradientDrawable()
        shape.shape = GradientDrawable.RECTANGLE
        shape.cornerRadii =
            floatArrayOf(radius, radius, radius, radius, radius, radius, radius, radius)
        shape.setColor(bgColor)
        shape.setStroke(stroke, borderColor)
        return shape
    }

    fun createBg(
        bgColor: String,
        radius: FloatArray
    ): GradientDrawable {
        val shape = GradientDrawable()
        shape.shape = GradientDrawable.RECTANGLE
        shape.cornerRadii =
            radius
        shape.setColor(Color.parseColor(bgColor))
        return shape
    }

    fun showToast(message: String, context: Context) {
        GlobalScope.launch(Dispatchers.Main) {
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }

    fun changeDPtoPixels(dp: Float, context: Context) = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP, dp, context.resources.displayMetrics
    ).toInt()

    fun showCustomToastWhileStreaming(message: String, context: Context) {
        GlobalScope.launch(Dispatchers.Main) {
            val layoutInflater =
                LayoutInflater.from(context)
                    .inflate(R.layout.custom_toast_while_streaming, null) as RelativeLayout
            (layoutInflater.findViewById<TextView>(R.id.toastText)).text = message
            val toast = Toast(context)
            toast.duration = Toast.LENGTH_SHORT
            toast.setGravity(Gravity.TOP or Gravity.HORIZONTAL_GRAVITY_MASK, 0, 0)
            toast.view = layoutInflater //setting the view of custom toast layout
            toast.show()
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

    fun getVersionAndBuildNumber(activity: Context): Pair<String, String> {
        try {
            val pInfo: PackageInfo = activity.packageManager.getPackageInfo(activity.packageName, 0)

            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                Pair(pInfo.versionName.toString(), pInfo.longVersionCode.toString())
            } else {
                Pair(pInfo.versionName.toString(), pInfo.versionCode.toString())
            }

        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
        }
        return Pair("", "")
    }

    fun colorFromReference(context: Context, attr: Int): Int {
        val typedValue = TypedValue()
        val theme: Theme = context.theme
        theme.resolveAttribute(attr, typedValue, true)
        return typedValue.data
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

}