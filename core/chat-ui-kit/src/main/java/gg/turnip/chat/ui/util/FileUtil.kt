package gg.turnip.chat.ui.util

import android.content.Context
import android.graphics.drawable.Drawable
import gg.turnip.chat.ui.R
import java.text.CharacterIterator
import java.text.StringCharacterIterator

object FileUtil {

    fun convertDurationToHumanReadableFormat(milliSeconds : Long):String{
        val sec=  milliSeconds/1000
        val seconds = sec % 60
        var minutes = sec / 60
        if (minutes >= 60) {
            val hours = minutes / 60
            minutes %= 60
            if (hours >= 24) {
                val days = hours / 24
                return String.format("%d days %02d:%02d:%02d", days, hours % 24, minutes, seconds)
            }
            return String.format("%02d:%02d:%02d", hours, minutes, seconds)
        }
        return String.format("%02d:%02d", minutes, seconds)
    }
    fun humanReadableByteCountBin(bytes: Long): String? {
        val absB = if (bytes == Long.MIN_VALUE) Long.MAX_VALUE else Math.abs(bytes)
        if (absB < 1024) {
            return "$bytes B"
        }
        var value = absB
        val ci: CharacterIterator = StringCharacterIterator("KMGTPE")
        var i = 40
        while (i >= 0 && absB > 0xfffccccccccccccL shr i) {
            value = value shr 10
            ci.next()
            i -= 10
        }
        value *= java.lang.Long.signum(bytes).toLong()
        return java.lang.String.format("%.1f %cB", value / 1024.0, ci.current())
    }


    fun humanReadableMimeType(mimeTypeMap: String):String{
        val supportedMimeTypes = mapOf(
            "application/msword" to "doc",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document" to "docx",
            "application/pdf" to "pdf",
            "text/rtf" to "rtf",
            "application/rtf" to "rtf",
            "application/x-rtf" to "rtf",
            "text/richtext" to "rtf",
            "text/plain" to "txt",
            "application/vnd.ms-powerpoint" to "ppt",
            "application/vnd.openxmlformats-officedocument.presentationml.presentation" to "pptx",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" to "xlsx",
            "application/vnd.ms-excel" to "xls",
            "video/mp4" to "mp4",
            "video/quicktime" to "mov",
            "video/x-msvideo" to "avi",
            "video/x-ms-wmv" to "wmv",
            "audio/m4a" to "MPEG-4",
            "audio/mpeg" to "mp3",
            "audio/x-wav" to "wav",
            "audio/mp4" to "m4a",
            "audio/aac" to "aac",
            "audio/mp3" to "mp3",
        )
        return supportedMimeTypes.get(mimeTypeMap)?:""

    }

    fun getfileThumbnail(mimeTypeMap: String,context: Context): Drawable?{
        val supportedMimeTypes = mapOf(
            "application/msword" to R.drawable.ic_doc_icon,
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document" to R.drawable.ic_doc_icon,
            "application/pdf" to R.drawable.ic_pdf_icon,
            "text/rtf" to  R.drawable.ic_doc_icon,
            "application/rtf"  to R.drawable.ic_doc_icon,
            "application/x-rtf" to  R.drawable.ic_doc_icon,
            "text/richtext" to  R.drawable.ic_doc_icon,
            "text/plain" to  R.drawable.ic_doc_icon,
            "application/vnd.ms-powerpoint" to  R.drawable.ic_ppt_icon,
            "application/vnd.openxmlformats-officedocument.presentationml.presentation"  to R.drawable.ic_ppt_icon,
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" to R.drawable.ic_xls_icon,
            "application/vnd.ms-excel" to  R.drawable.ic_xls_icon,
            "video/mp4" to R.drawable.ic_mp4_icon,
            "video/quicktime" to R.drawable.ic_mp4_icon,
            "video/x-msvideo" to R.drawable.ic_mp4_icon,
            "video/x-ms-wmv" to R.drawable.ic_mp4_icon,
            "audio/m4a" to R.drawable.ic_mp3_icon,
            "audio/mpeg" to R.drawable.ic_mp3_icon,
            "audio/x-wav" to R.drawable.ic_mp3_icon,
            "audio/mp4" to R.drawable.ic_mp3_icon,
            "audio/aac" to R.drawable.ic_mp3_icon,
            "audio/mp3" to R.drawable.ic_mp3_icon,

        )

      return   supportedMimeTypes[mimeTypeMap]?.let { context.resources.getDrawable(it) }

    }


//    fun fileIcon(mimeTypeMap: String):Int{
//        val supportedMimeTypes = mapOf(
//            "application/msword" to R.drawable.ic_download_file_icon,
//            "application/vnd.openxmlformats-officedocument.wordprocessingml.document" to "docx",
//            "application/pdf" to "pdf",
//            "text/rtf" to "rtf",
//            "application/rtf" to "rtf",
//            "application/x-rtf" to "rtf",
//            "text/richtext" to "rtf",
//            "text/plain" to "txt",
//            "application/vnd.ms-powerpoint" to "ppt",
//            "application/vnd.openxmlformats-officedocument.presentationml.presentation" to "pptx",
//            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" to "xlsx",
//            "application/vnd.ms-excel" to "xls"
//        )
//
//        return supportedMimeTypes.get(mimeTypeMap)?:0
//
//    }

}
