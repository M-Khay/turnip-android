package `in`.tradelab.android.util

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Resources.Theme
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.telephony.TelephonyManager
import android.util.TypedValue
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.FragmentTransaction
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamQuality.StreamQualityDialog
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamerError.ErrorParam
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamerError.StreamerErrorBottomSheet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.*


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

}