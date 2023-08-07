package com.rooms.ui.bottomSheetDialog

import gg.turnip.streamer.utils.Log
import java.text.SimpleDateFormat
import java.util.*

object DateTimeUtil {
    var monthName = arrayOf(
        "Jan",
        "Feb",
        "Mar",
        "Apr",
        "May",
        "Jun",
        "Jul",
        "Aug",
        "Sep",
        "Oct",
        "Nov",
        "Dec"
    )
    var date = arrayOf(
        "0",
        "1st",
        "2nd",
        "3rd",
        "4th",
        "5th",
        "6th",
        "7th",
        "8th",
        "9th",
        "10th",
        "11th",
        "12th",
        "13th",
        "14th",
        "15th",
        "16th",
        "17th",
        "18th",
        "19th",
        "20th",
        "21st",
        "22nd",
        "23rd",
        "24th",
        "25th",
        "26th",
        "27th",
        "28th",
        "29th",
        "30th",
        "31st"
    )

    fun getFormattedDateTime(epochTime: String?): String? {

        try {
            epochTime?.let {

                val simpleDateFormat = SimpleDateFormat("dd MMMM yyyy,HH:mm:ss", Locale.ENGLISH)
                val formattedTimestamp =
                    simpleDateFormat.format(epochTime.toLong() * 1000L).split(",")
                val formattedDate = formattedTimestamp[0]
                val formattedTime = formattedTimestamp[1]
                Log.d("time ", formattedTime)
                Log.d("time ", formattedDate)
                val date = date[formattedDate.substring(0, 2).toInt()]
                val month = formattedDate.substring(3, 6)
                val hour = formattedTime.substring(0, 2).toInt()
                val minute = formattedTime.substring(3, 5).toInt()
                var time: String =
                    if (minute > 9) {
                        if (hour < 12) "$hour:$minute am" else if (hour == 12) "${hour}:$minute pm" else "${hour - 12}:$minute pm"
                    } else if (minute > 0) {
                        if (hour < 12) "$hour:0$minute am" else if (hour == 12) "${hour}:0$minute pm" else "${hour - 12}:0$minute pm"
                    } else {
                        if (hour < 12) "$hour am" else if (hour == 12) "$hour pm" else "${hour - 12} pm"
                    }
                val readableTimeStamp = "$date $month | $time"
                Log.d("timezzzz ", "H$readableTimeStamp")

                return readableTimeStamp
            }

        } catch (e: Exception) {
            Log.d("Exception", e.localizedMessage)
        }

        return null
    }

    fun getDateAndMonth(epochTime: String?): Pair<String, String>? {
        epochTime?.let {
            val inputFormat =
                SimpleDateFormat(
                    "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                    Locale.US
                ).parse(it)
            var day = inputFormat?.date.toString()
            var month = inputFormat?.month

            if (day.endsWith("1") && !day.endsWith("11")) {
                return Pair("${day}st", monthName[month ?: 1])
            } else if (day.endsWith("2") && !day.endsWith("12")) {
                return Pair("${day}nd", monthName[month ?: 1])
            } else if (day.endsWith("3") && !day.endsWith("13")) {
                return Pair("${day}rd", monthName[month ?: 1])
            } else
                return Pair("${day}th", monthName[month ?: 1])

        }
        return null
    }


}