package `in`.tradelab.android.util

import android.content.Context
import android.content.res.Resources.Theme
import android.graphics.*
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.LayoutInflater
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.FragmentActivity
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamerError.ErrorParam
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamerError.StreamerErrorBottomSheet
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
        GlobalScope.launch(Dispatchers.Main) {
            val dialog =
                StreamerErrorBottomSheet.newInstance(error)
            dialog.show(activity.supportFragmentManager, dialog.tag)
        }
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