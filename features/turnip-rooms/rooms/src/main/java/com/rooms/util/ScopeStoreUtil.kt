package com.rooms.util

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.util.Log
import java.io.*

object StorageUtils {

    fun copyFileIntoFilesDir(context: Context, fileUri: Uri) : File?{
            // r for read
            try {
                val parcelFileDescriptor =
                    context.contentResolver.openFileDescriptor(fileUri, "r", null)
                val inputStream = FileInputStream(parcelFileDescriptor?.fileDescriptor)
                val destinationFile = File(context.filesDir,
                    context.contentResolver.getFileName(fileUri))
                val outputStream = FileOutputStream(destinationFile)
                copy(inputStream, outputStream)
                inputStream.close()
                outputStream.close()
                return destinationFile
            } catch (e: Exception) {
                Log.e("ScopeStoreUtils", "copyFileIntoFilesDir: Exception: $e")
            }
        return null
    }

    fun getImageIdForPath(path: String): Long {
        val paths = path.split("/")
        return paths[paths.size-1].toLong()
    }


    private fun ContentResolver.getFileName(fileUri: Uri): String {
        var name = ""
        val returnCursor = this.query(fileUri, null, null, null, null)
        if (returnCursor != null) {
            val nameIndex = returnCursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            returnCursor.moveToFirst()
            name = returnCursor.getString(nameIndex)
            returnCursor.close()
        }
        return name
    }


    @Throws(IOException::class)
    fun copy(input: InputStream?, output: OutputStream?): Int {
        val count = copyLarge(input!!, output!!)
        return if (count > Int.MAX_VALUE) {
            -1
        } else count.toInt()
    }


    private const val DEFAULT_BUFFER_SIZE = 1024 * 4


    @Throws(IOException::class)
    fun copyLarge(input: InputStream, output: OutputStream): Long {
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        var count: Long = 0
        var n: Int
        while (-1 != input.read(buffer).also { n = it }) {
            output.write(buffer, 0, n)
            count += n.toLong()
        }
        return count
    }


}