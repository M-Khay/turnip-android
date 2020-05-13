package gg.turnip.streamer.utils

import android.content.Context
import android.os.Environment
import java.io.File
import java.lang.Long

class FileUtils {
    companion object {
        private fun getPath(context: Context): String? {
            val outputFile = File(
                context.getExternalFilesDir(
                    Environment.DIRECTORY_MOVIES
                ).toString() + "/turnip", "rtmp-Screen-record-" +
                        Long.toHexString(System.currentTimeMillis()) + ".mp4"
            )
            if (!outputFile.parentFile.exists()) {
                outputFile.parentFile.mkdirs()
            }
            return outputFile.absolutePath
        }
    }
}