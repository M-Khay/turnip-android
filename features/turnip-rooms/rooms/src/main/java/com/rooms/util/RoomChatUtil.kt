package com.rooms.util

import android.util.Patterns

object RoomChatUtil {

    private val videoMimeTypes = listOf(
        "video/mp4",
        "video/quicktime",
        "video/x-msvideo",
        "video/x-ms-wmv"
    )

    val fileMimeTypes = mapOf(
        "application/msword" to ".doc",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document" to ".docx",
        "application/pdf" to ".pdf",
        "text/rtf" to ".rtf",
        "application/rtf" to ".rtf",
        "application/x-rtf" to ".rtf",
        "text/richtext" to ".rtf",
        "text/plain" to ".txt",
        "application/vnd.ms-powerpoint" to "ppt",
        "application/vnd.openxmlformats-officedocument.presentationml.presentation" to "pptx",
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" to "xlsx",
        "application/vnd.ms-excel" to "xls",
        "video/x-ms-wmv" to "Windows Media",
        "audio/m4a" to "MPEG-4",
        "audio/mpeg" to "mp3",
        "audio/x-wav" to "wav",
        "audio/mp4" to "m4a",
        "audio/aac" to "aac",
        "audio/mp3" to "mp3",
    )

    fun getSupportedVideoMimeTypes() = videoMimeTypes

    fun getSupportedFileMimeTypes() = fileMimeTypes

    fun containsLink(input: String): Boolean {
        var result = false
        var reg =
            Regex("([a-zA-Z0-9]+://)?([a-zA-Z0-9_]+:[a-zA-Z0-9_]+@)?([a-zA-Z0-9.-]+\\.[A-Za-z]{2,4})(:[0-9]+)?(/.*)?")
        if (reg.containsMatchIn(input)) {
            result = true
        }
        val parts = input.split("\\s+".toRegex()).toTypedArray()
        for (item in parts) {
            if (Patterns.WEB_URL.matcher(input).matches()) {
                result = true
                break
            }
        }
        return result
    }

}