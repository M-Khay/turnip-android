package com.turnipstyle.util

import android.content.Context
import android.text.SpannableString
import android.text.style.UnderlineSpan

object TextUtil {
    // pass id's for the text
    fun getUnderLinedText(
        context: Context,
        completeText: Int,
        textToUnderline: Int
    ): SpannableString {

        val resultText = SpannableString(context.getString(completeText))
        return try {
            val textToUnderlineSpan = context.getString(textToUnderline)
            val startIndex = resultText.indexOf(textToUnderlineSpan, 0, true)
            resultText.setSpan(
                UnderlineSpan(),
                startIndex,
                startIndex + textToUnderlineSpan.length,
                0
            )
            resultText
        } catch (exception: Exception) {
            resultText
        }
    }

    fun getUnderLinedText(
        context: Context,
        completeText: Int,
        vararg textToUnderline: Int
    ): SpannableString {

        val resultText = SpannableString(context.getString(completeText))
        textToUnderline.forEach {
            val textToUnderlineSpan = context.getString(it)
            val startIndex = resultText.indexOf(textToUnderlineSpan, 0, true)
            resultText.setSpan(
                UnderlineSpan(),
                startIndex,
                startIndex + textToUnderlineSpan.length,
                0
            )
        }

        return resultText

    }
}