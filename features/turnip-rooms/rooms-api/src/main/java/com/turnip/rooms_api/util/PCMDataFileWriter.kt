package com.turnip.rooms_api.util

import android.R.attr.bitmap
import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import java.io.*
import java.util.*


class PCMDataFileWriter(val context: Context, val fileName: String) {

    private var os: OutputStream? = null
    var BufferElements2Rec = 4096 / 2 // want to play 2048 (2K) since 2 bytes we

    // use only 1024
    var BytesPerElement = 2 // 2 bytes in 16bit format

    init {
        try {
            createFileForData(fileName)
            Log.d(TAG, ": file created")
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
        }
    }

    private fun createFileForData(filePath: String) {

        os = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver: ContentResolver = context.contentResolver
            val contentValues = ContentValues()
            contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, "$filePath.pcm")
            contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DCIM)
            val imageUri: Uri? = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            imageUri?.let {
                resolver.openOutputStream(it)
            }
        } else {
            val imagesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM)
                .toString()
            val image = File(imagesDir, "$filePath.pcm")
            FileOutputStream(image)
        }

    }

    fun write(byteArray: ByteArray) {
        try {
            os?.write(byteArray, 0, byteArray.size)
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    fun close() {
        try {
            os?.close()
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    companion object {
        const val TAG = "PCMDataFileWriter"
    }

}