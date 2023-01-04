package com.turnipstyle.util

import android.content.Context
import android.text.SpannableString
import android.text.style.UnderlineSpan

object TextUtil {
    // pass id's for the text
    fun getUnderLineText(
        context: Context,
        completeText: Int,
        textToUnderline: Int
    ): SpannableString {

        val resultText = SpannableString(context.getString(completeText))
        val textToUnderlineSpan = context.getString(textToUnderline)

        val startIndex = resultText.indexOf(textToUnderlineSpan, 0, true)

        resultText.setSpan(UnderlineSpan(), startIndex, startIndex+textToUnderlineSpan.length, 0)
        return resultText

    }
}