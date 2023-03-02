package com.rooms.util

import android.text.format.DateFormat
import com.turnipstyle.UiUtil.DateFormats.MILLISECONDS_FORMAT_2
import gg.turnip.streamer.utils.Log
import java.text.SimpleDateFormat
import java.util.*

object DateTimeUtil {


    var month = arrayOf(
        "Jan",
        "Feb",
        "Mar",
        "Apr",
        "May",
        "June",
        "July",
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

    fun getFormattedDateTimeAsDateAndTime(
        epochTime: String?,
        format: String? = MILLISECONDS_FORMAT_2,
        locale: Locale? = Locale.ENGLISH
    ): String? {

        try {
            epochTime?.let {
                val simpleDateFormat = SimpleDateFormat(format, locale)
                val formattedTimestamp =
                    simpleDateFormat.format(epochTime.toLong() * 1000L).split(",")
                val formattedDate = formattedTimestamp[0]
                val formattedTime = formattedTimestamp[1]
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

    fun getDateTimeInUTC(epochTime: String): String {
        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", Locale.UK)
            val netDate = Date(epochTime.toLong() * 1000)
            return sdf.format(netDate)
        } catch (e: Exception) {
            Log.d("Exception", e.localizedMessage)
        }
        return epochTime
    }

    fun getFormattedDateAndTimeAsHoursAgo(neededTimeSeconds: Long?): String {
        val neededTimeInMilliseconds = neededTimeSeconds?.times(1000)
        neededTimeInMilliseconds?.let {
            val nowTime = Calendar.getInstance()
            val neededTime = Calendar.getInstance()
            neededTime.timeInMillis = neededTimeInMilliseconds
//            return
            if (neededTime[Calendar.YEAR] - nowTime[Calendar.YEAR]<=1) {
//                if (neededTime[Calendar.MONTH] == nowTime[Calendar.MONTH]) {
                return when {
                    nowTime[Calendar.DATE] == neededTime[Calendar.DATE] -> {
                        //here return like "Today at 12:00"
                        val cal = Calendar.getInstance(Locale.ENGLISH)
                        cal.timeInMillis = neededTimeInMilliseconds
                        val am_pm = cal.get(Calendar.AM_PM)

                        "${
                            DateFormat.format(
                                "HH:mm", neededTime
                            )
                        } ${
                            if (am_pm > 0) {
                                "PM"
                            } else {
                                "AM"
                            }
                        }"
                    }
                    nowTime[Calendar.DATE] - neededTime[Calendar.DATE] >= 1 -> {
                        val daysAgo = nowTime[Calendar.DATE] - neededTime[Calendar.DATE]
                        //here return like "Yesterday at 12:00"
                        "$daysAgo ${
                            if (daysAgo > 1) {
                                "days"
                            } else {
                                "day"
                            }
                        } ago"
                    }
                    Math.abs((nowTime[Calendar.DATE] - neededTime[Calendar.DATE])) > 7 -> {
                        val weeksAgo =
                            Math.abs((nowTime[Calendar.DATE] - neededTime[Calendar.DATE])) / 7
                        //here return like "Yesterday at 12:00"

                        "$weeksAgo ${
                            if (weeksAgo > 1) {
                                "weeks"
                            } else {
                                "week"
                            }
                        } ago"
                    }

                    else -> {
                        //here return like "May 31, 12:00"
                        DateFormat.format("MMMM d, HH:mm", neededTime).toString()
                    }
                }
            }
//                } else {
//                    val monthsAgo = nowTime[Calendar.MONTH] - neededTime[Calendar.MONTH]
//                    //here return like "May 31, 12:00"
//                    "$monthsAgo ${
//                        if (monthsAgo > 1) {
//                            "months"
//                        } else {
//                            "month"
//                        }
//                    } ago"
//                }
//            } else {
            val yearAgo = nowTime[Calendar.YEAR] - neededTime[Calendar.YEAR]
            //here return like "May 31, 12:00"
            "$yearAgo ${
                if (yearAgo > 1) {
                    "years"
                } else {
                    "year"
                }
            } ago"
//            DateFormat.format("MMMM dd yyyy, HH:mm", neededTime).toString()
//            }
        }
        return ""
    }


    private const val SECOND = 1
    private const val MINUTE = 60 * SECOND
    private const val HOUR = 60 * MINUTE
    private const val DAY = 24 * HOUR
    private const val WEEK = 7 * DAY
    private const val YEAR = 52 * WEEK

    private fun currentDate(): Long {
        val calendar = Calendar.getInstance()
        return calendar.timeInMillis
    }

    // Long: time in millisecond
    fun formattedTimeToTimeAgo( timeToFormateInSeconds:Long): String {
        val time = timeToFormateInSeconds.times(1000)
        val now = currentDate()

        // convert back to second
        val diff = (now - time) / 1000

        return when {
            diff < MINUTE -> "Just now"
            diff < 2 * MINUTE -> "1m"
            diff < 60 * MINUTE -> "${diff / MINUTE}m"
            diff < 2 * HOUR -> "1h"
            diff < 24 * HOUR -> "${diff / HOUR}h"
            diff < 2 * DAY -> "1d"
            diff < 7 * DAY -> "${diff / DAY}d"
            diff < 2 * WEEK -> "1w"
            diff < 52 * WEEK -> "${diff / WEEK}w"
            diff < 2 * YEAR -> "1y"
            else -> "${diff / YEAR}y"
        }
    }
}

