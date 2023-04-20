package com.turnipstyle.util

import android.content.Context
import android.text.Editable
import android.text.SpannableString
import android.text.TextWatcher
import android.text.style.UnderlineSpan
import android.widget.EditText
import androidx.annotation.CheckResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.onStart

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

    @ExperimentalCoroutinesApi
    @CheckResult
    fun EditText.textChanges(): Flow<CharSequence?> {
        return callbackFlow<CharSequence?> {
            val listener = object : TextWatcher {
                override fun afterTextChanged(s: Editable?) = Unit
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) = Unit

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    trySend(s)
                }
            }
            addTextChangedListener(listener)
            awaitClose { removeTextChangedListener(listener) }
        }.onStart { }

    }

}