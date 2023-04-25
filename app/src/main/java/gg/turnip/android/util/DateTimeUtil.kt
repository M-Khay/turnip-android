package gg.turnip.android.util

import android.os.Build
import java.time.Month
import java.time.format.TextStyle
import java.util.*

object DateTimeUtil {

    fun getFormattedDateForBirthday(year:Int, month:Int, day :Int):String{
        val result =  java.lang.StringBuilder()
        var monthName = month.toString()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
          monthName= Month.of(month+1).getDisplayName( TextStyle.SHORT , Locale.ENGLISH )
        }
        result.append("${day} ${monthName} ${year}")
        return result.toString()



    }

}