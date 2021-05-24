package com.turnipstyle

import android.util.Log
import android.widget.EditText
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.*

object UiUtil {

    const val TAG = "UiUtil"

    fun editTextMinAgeValidation(
        editText: EditText,
        minAge: Int,
        format: String,
        showError: Boolean
    ): Boolean {
        val ageText = editText.text.toString()
        if (ageText.isEmpty() && showError) {
            editText.error = "Date is mandatory"
        }
        val age = getAgeForFormat(ageText, format)
        if (ageText.length != format.length || age == null) {
            if (showError) {
                editText.error = "Date format not valid"
            }
            return false
        }

        if (age < minAge) {
            if (showError) {
                editText.error = "Min age criteria not met"
            }
            return false
        }
        return true
    }

    fun editTextMinLengthValidation(
        editText: EditText,
        minLength: Int,
        showError: Boolean
    ): Boolean {
        if (editText.text.length < minLength) {
            if (showError) {
                editText.error = "Min characters should be $minLength"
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

    fun editTextMatchValidation(textToMatch : String, editText: EditText, showError: Boolean, errorText: String?): Boolean {
        val text : String = editText.text.toString()
        if (text != textToMatch) {
            if (showError) {
                editText.error = errorText ?: ""
            }
            return false
        }
        return true
    }

    fun changeDateFormat(dateToFormat : String, currentFormat : String, newFormat : String) : String {
        try {
            val originalFormat: DateFormat = SimpleDateFormat(currentFormat, Locale.ENGLISH)
            val targetFormat: DateFormat = SimpleDateFormat(newFormat, Locale.ENGLISH)
            val date = originalFormat.parse(dateToFormat)
            return targetFormat.format(date!!)
        } catch (e :Exception) {
            Log.e(TAG, "changeDateFormat: ", e)
        }
        return dateToFormat
    }

}



