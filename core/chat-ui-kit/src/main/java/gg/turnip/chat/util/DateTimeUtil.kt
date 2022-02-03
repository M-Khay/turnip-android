package gg.turnip.chat.util

import android.text.format.DateFormat
import java.util.*

object DateTimeUtil {
    fun getChatMessageTimeStamp(epochTime: Long): String {
        return turnipChatTimeFormatter(epochTime)
    }

    private fun turnipChatTimeFormatter(neededTimeMilis: Long): String {
        val nowTime = Calendar.getInstance()
        val neededTime = Calendar.getInstance()
        neededTime.timeInMillis = neededTimeMilis
        return if (neededTime[Calendar.YEAR] == nowTime[Calendar.YEAR]) {
            if (neededTime[Calendar.MONTH] == nowTime[Calendar.MONTH]) {
                when {
                    nowTime[Calendar.DATE] == neededTime[Calendar.DATE] -> {
                        //here return like "Today at 12:00"
                        val cal = Calendar.getInstance(Locale.ENGLISH)
                        cal.timeInMillis = neededTimeMilis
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
                    else -> {
                        //here return like "May 31, 12:00"
                        DateFormat.format("MMMM d, HH:mm", neededTime).toString()
                    }
                }
            } else {
                val monthsAgo = nowTime[Calendar.MONTH] - neededTime[Calendar.MONTH]
                //here return like "May 31, 12:00"
                "$monthsAgo ${
                    if (monthsAgo > 1) {
                        "months"
                    } else {
                        "month"
                    }
                } ago"
            }
        } else {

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
        }
    }

}