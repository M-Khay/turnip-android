package com.turnipstyle

import android.content.Context
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Rect
import android.graphics.Shader
import android.text.Html
import android.text.format.DateUtils
import android.util.Log
import android.util.TypedValue
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.text.HtmlCompat
import com.example.turnip_app_style.R
import com.turnipstyle.UiUtil.DateFormats.MILLISECONDS_FORMAT
import java.io.ByteArrayOutputStream
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.regex.Pattern


object UiUtil {

    const val TAG = "UiUtil"
    const val REGEX_PAN_CARD = "[A-Z]{5}[0-9]{4}[A-Z]{1}"
    const val REGEX_IFSC = "^[A-Z]{4}0[A-Z0-9]{6}\$"

    fun editTextMinAgeValidation(
        editText: EditText,
        minAge: Int,
        format: String,
        showError: Boolean,
        ageError: String?
    ): Boolean {
        val ageText = editText.text.toString()
        if (ageText.isEmpty() && showError) {
            editText.error = "Date is mandatory"
        }
        val age = getAgeForFormat(ageText, format)
        if (ageText.length != format.length || age == null) {
            if (showError) {
                editText.error = "Date format is invalid"
            }
            return false
        }

        if (age < minAge) {
            if (showError) {
                editText.error = ageError ?: "Min age criteria not met"
            }
            return false
        }
        return true
    }

    fun isVisible(view: View?): Boolean {
        if (view == null) {
            return false
        }
        if (!view.isShown) {
            return false
        }
        val actualPosition = Rect()
        view.getGlobalVisibleRect(actualPosition)
        val screenWidth = getScreenWidth()
        val screenHeight = getScreenHeight()
        val screen = Rect(0, 0, screenWidth, screenHeight)
        return actualPosition.intersect(screen) &&  view.y < screenHeight - view.height
    }

    fun editTextMinLengthValidation(
        editText: EditText,
        minLength: Int,
        showError: Boolean,
        errorText: String?
    ): Boolean {
        if (editText.text.length < minLength) {
            if (showError) {
                editText.error = errorText
            }
            return false
        }
        return true
    }

    fun editTextEmptyValidation(editText: EditText, showError: Boolean): Boolean {
        if (editText.text.toString().isEmpty()) {
            if (showError) {
                editText.error = "Field can not be empty"
            }
            return false
        }
        return true
    }


    private fun getAgeForFormat(ageText: String, format: String): Int? {

        try {
            val sdf = SimpleDateFormat(format, Locale.UK)
            val dateText: Date? = sdf.parse(ageText)

            dateText?.let {
                val todayDate = Calendar.getInstance()
                val givenDate = Calendar.getInstance()
                givenDate.time = it

                val year: Int = givenDate.get(Calendar.YEAR)
                val month: Int = givenDate.get(Calendar.MONTH)
                val day: Int = givenDate.get(Calendar.DAY_OF_MONTH)

                givenDate.set(year, month + 1, day)

                var yearsPassed: Int = todayDate.get(Calendar.YEAR) - givenDate.get(Calendar.YEAR)
                if (todayDate.get(Calendar.DAY_OF_YEAR) < givenDate.get(Calendar.DAY_OF_YEAR)) {
                    yearsPassed -= 1
                }

                return yearsPassed
            }
        } catch (e: Exception) {
            Log.e(TAG, e.message, e)
        }

        return null
    }

    fun editTextMatchValidation(
        textToMatch: String,
        editText: EditText,
        showError: Boolean,
        errorText: String?
    ): Boolean {
        val text: String = editText.text.toString()
        if (text != textToMatch) {
            if (showError) {
                editText.error = errorText ?: ""
            }
            return false
        }
        return true
    }

    fun changeDateFormat(dateToFormat: String, currentFormat: String, newFormat: String): String {
        try {
            val originalFormat: DateFormat = SimpleDateFormat(currentFormat, Locale.ENGLISH)
            val targetFormat: DateFormat = SimpleDateFormat(newFormat, Locale.ENGLISH)
            val date = originalFormat.parse(dateToFormat)
            return targetFormat.format(date!!)
        } catch (e: Exception) {
            Log.e(TAG, "changeDateFormat: ", e)
        }
        return dateToFormat
    }

    fun changeUTCDateFormat(
        dateToFormat: String,
        currentFormat: String,
        newFormat: String
    ): String {
        try {
            val originalFormat: DateFormat = SimpleDateFormat(currentFormat, Locale.ENGLISH)
            originalFormat.timeZone = TimeZone.getTimeZone("UTC")
            val targetFormat: DateFormat = SimpleDateFormat(newFormat, Locale.ENGLISH)
            targetFormat.timeZone = TimeZone.getTimeZone("Asia/Kolkata")
            val date = originalFormat.parse(dateToFormat)
            return targetFormat.format(date!!)
        } catch (e: Exception) {
            Log.e(TAG, "changeDateFormat: ", e)
        }
        return dateToFormat
    }

    fun editTextPanCardValidation(et: EditText, showError: Boolean, context: Context): Boolean {
        val text = et.text
        if (text.length != 10) {
            if (showError) {
                et.error = context.getString(R.string.pan_card_digit_error)
            }
            et.requestFocus()
            return false
        }
        if (Pattern.compile(REGEX_PAN_CARD).matcher(text).matches().not()) {
            if (showError) {
                et.error = context.getString(R.string.pan_card_invalid)
            }
            et.requestFocus()
            return false
        }
        return true
    }

    fun editTextIFSCValidation(et: EditText, showError: Boolean, context: Context): Boolean {
        val text = et.text
        if (text.length != 11) {
            if (showError) {
                et.error = context.getString(R.string.ifsc_digit_error)
            }
            return false
        }
        if (Pattern.compile(REGEX_IFSC).matcher(text).matches().not()) {
            if (showError) {
                et.error = context.getString(R.string.ifsc_invalid)
            }
            return false
        }
        return true
    }

    fun getScreenWidth(): Int {
        return Resources.getSystem().getDisplayMetrics().widthPixels
    }

    fun getScreenHeight(): Int {
        return Resources.getSystem().getDisplayMetrics().heightPixels
    }

    fun getShortDateFormatToShow(createdAt: String): String {
        if (createdAt.isEmpty()) {
            return "dd MMM hh:mm a"
        }
        val originalFormat: DateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.ENGLISH)
        originalFormat.timeZone = TimeZone.getTimeZone("UTC")
        val isToday: Boolean = originalFormat.parse(createdAt)?.time?.let {
            DateUtils.isToday(it)
        } ?: false
        return if (isToday) "hh:mm a" else "dd MMM hh:mm a"
    }


    fun setGradientTextToTextView(
        context: Context,
        tv: TextView,
        text: String,
        startColor: Int,
        endColor: Int
    ) {
        tv.text = text
        val width = tv.paint.measureText(text)
        tv.paint.shader = LinearGradient(
            0f, 0f, width, tv.textSize,
            intArrayOf(
                ContextCompat.getColor(context, startColor),
                ContextCompat.getColor(context, endColor)
            ),
            null,
            Shader.TileMode.CLAMP
        )
    }

    fun getPresentationStringForCount(number: Int?): String {
        return when {
            number == null -> {
                "-"
            }
            number < 1000 -> {
                number.toString()
            }
            else -> {
                String.format("%.1f", number * 1.0 / 1000) + "K"
            }
        }
    }

    fun getTodayTimeStamp(): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = System.currentTimeMillis()
        cal[Calendar.HOUR_OF_DAY] = 0 //set hours to zero
        cal[Calendar.MINUTE] = 0 // set minutes to zero
        cal[Calendar.SECOND] = 0 //set seconds to zero
        Log.i("Time", cal.time.toString())
        return cal.timeInMillis
    }

    fun getYesterdayTimestamp(): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = System.currentTimeMillis()
        cal.add(Calendar.DATE,-1)
        cal[Calendar.HOUR_OF_DAY] = 0 //set hours to zero
        cal[Calendar.MINUTE] = 0 // set minutes to zero
        cal[Calendar.SECOND] = 0 //set seconds to zero
        Log.i("Time", cal.time.toString())
        return cal.timeInMillis
    }

    fun getWeekTimeStamp(): Long {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DATE, -7)
        return cal.timeInMillis
    }

    object DateFormats {
        const val MONTH_DATE = "MMM dd"
        const val MILLISECONDS_FORMAT = "yyyy-MM-dd'T'HH:mm:ss"
        const val MILLISECONDS_FORMAT_2 = "dd MMMM yyyy,HH:mm:ss"
    }

    fun getTimestampOfUTC(dateString: String): Long {
        val sdf = SimpleDateFormat(MILLISECONDS_FORMAT, Locale.UK)
        val date = sdf.parse(dateString)
        return date!!.time
    }

    fun getTimestampOfLocal(dateString: String): Long {
        val sdf = SimpleDateFormat(MILLISECONDS_FORMAT, Locale.getDefault())
        val date = sdf.parse(dateString)
        return date!!.time
    }

    fun getTimeElapsedInString(timeStampMillis: Long): String {
        return when (val minutesPassed: Long =
            (System.currentTimeMillis() - timeStampMillis) / 60000) {
            in  0 .. 0 -> {
                "Now"
            }
            in 1..59 -> {
                "$minutesPassed m"
            }
            in 60..1440 -> {
                "${minutesPassed / 60} h"
            }
            else -> {
                "${minutesPassed / 1440} d"
            }
        }
    }

    fun getUnlocksInText(timeStampMillis: Long, context : Context): String {
        val c = Calendar.getInstance()
        val utcOffset = c[Calendar.ZONE_OFFSET] + c[Calendar.DST_OFFSET]
        return when (val minutesToEvent: Long = (timeStampMillis - (System.currentTimeMillis()-utcOffset) ) / 60000) {
            in  Integer.MIN_VALUE .. 0 -> {
                "Dropping soon..."
            }

            in 1..59 -> {
                "Drops in an hour"
            }
            in 60..1439 -> {
                "Drops in ${minutesToEvent / 60} hrs"
            }
            in 1440..2880 -> {
                "Drops tomorrow"
            }
            else -> {
                "Drops in ${minutesToEvent / 1440} days"
            }
        }
    }


    fun getStringAsHTML(text: String?): String? {
        try {
            return text!!.replaceFirst("*", "<b>", true).replaceFirst("*", "</b>", true)
        } catch (e: Exception) {
            Log.e(TAG, "getStringAsHTML: ", e)
        }
        return text
    }

    fun setBoldTextToTextView(text: String, text2 : String, textView: TextView){
        try {
            setHTMLToTextView("<b>$text</b> $text2", textView)
        } catch ( e : Exception) {
            Log.e(TAG, "createBoldStringHTMLText: ", e)
            setHTMLToTextView( "$text $text2", textView)
        }
    }

    fun setHTMLToTextView(text: String?, textView: TextView) {
        textView.text = Html.fromHtml(getStringAsHTML(text), HtmlCompat.FROM_HTML_MODE_LEGACY)
    }

    fun dpToPx(dp: Float, context: Context): Int = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        dp,
        context.resources.displayMetrics
    ).toInt()

    public fun parseColorNonEmpty(colorString : String?) : Int{
        if (colorString.isNullOrEmpty().not()) {
            return Color.parseColor(colorString)
        }
        return Color.parseColor("#000000")
    }

    fun bitmapToByte(bitmap: Bitmap): ByteArray? {
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream)
        return stream.toByteArray()
    }

}



