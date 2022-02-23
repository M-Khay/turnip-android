package com.rooms.util

import android.content.Context
import android.database.Cursor
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import com.rooms.network.data.roomChat.ChatImageUploadRequest
import gg.turnip.streamer.utils.Log
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream


object ImageUtil {

    fun getRequestBodyForChatImageUpload(
        context: Context,
        imageUri: Uri,
        reason: String,
        roomId: String,
        clubId: String
    ): ChatImageUploadRequest? {
        try {
            val mimeType = context.contentResolver.getType(imageUri)
            val size = context.contentResolver.query(imageUri, null, null, null, null)
                ?.use { cursor ->
                    val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                    cursor.moveToFirst()
                    cursor.getLong(sizeIndex)
                }
            return ChatImageUploadRequest(mimeType ?: "", size ?: 1000, reason, roomId, clubId)
        } catch (e: Exception) {
            Log.e("ImageUtil", "getRequestBodyForUpload: ${e.localizedMessage}", e)
        }
        return null
    }


    fun getImageResolution(imageUri: Uri?, context: Context): Pair<Int, Int> {
        try {
//            val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
//                imageUri?.let {
//                    ImageDecoder.decodeBitmap(
//                        ImageDecoder.createSource(
//                            context.contentResolver,
//                            imageUri
//                        )
//                    )
//                }
//            } else {
//                MediaStore.Images.Media.getBitmap(context.contentResolver, imageUri)
//            }
//            return Pair(bitmap?.width?:0, bitmap?.height?:0)
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }

            val filePathColumn = arrayOf(MediaStore.Images.Media.DATA)
            val cursor: Cursor? = context.contentResolver.query(
                imageUri!!, filePathColumn, null, null, null
            )
            cursor?.moveToFirst()

            val columnIndex = cursor?.getColumnIndex(filePathColumn.get(0))
            val filePath = cursor?.getString(columnIndex!!)
            cursor?.close()
            val bitmap = BitmapFactory.decodeFile(filePath, options)
            val imageHeight: Int = options.outHeight
            val imageWidth: Int = options.outWidth
            return Pair(imageWidth?: 0, imageHeight?: 0)

        } catch (e: Exception) {

        }
        return Pair(0, 0)
    }

    fun scaleBitmap(imageUri: Uri, maxBytes: Long, context: Context): File? {
        val input = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            imageUri?.let {
                ImageDecoder.decodeBitmap(
                    ImageDecoder.createSource(
                        context.contentResolver,
                        imageUri
                    )
                )
            }
        } else {
            MediaStore.Images.Media.getBitmap(context.contentResolver, imageUri)
        }
        val currentWidth = input.width
        val currentHeight = input.height
        val currentPixels = currentWidth * currentHeight
        // Get the amount of max pixels:
        // 1 pixel = 4 bytes (R, G, B, A)
        val maxPixels = maxBytes / 4 // Floored
        if (currentPixels <= maxPixels) {
            // Already correct size:
            return bitmapToFile(input, "thumbnail.jpeg", context)
        }
        // Scaling factor when maintaining aspect ratio is the square root since x and y have a relation:
        val scaleFactor = Math.sqrt(maxPixels / currentPixels.toDouble())
        val newWidthPx = Math.floor(currentWidth * scaleFactor).toInt()
        val newHeightPx = Math.floor(currentHeight * scaleFactor).toInt()
//        Log.d(
//            "Scaled bitmap sizes are %1\$s x %2\$s when original sizes are %3\$s x %4\$s and currentPixels %5\$s and maxPixels %6\$s and scaled total pixels are: %7\$s",
//            newWidthPx,
//            newHeightPx,
//            currentWidth,
//            currentHeight,
//            currentPixels,
//            maxPixels,
//            newWidthPx * newHeightPx
//        )

        val resultingBitmap = Bitmap.createScaledBitmap(input, newWidthPx, newHeightPx, true)
        resultingBitmap.byteCount

        return bitmapToFile(resultingBitmap, "thumbnail.jpeg", context)
    }

    fun bitmapToFile(
        bitmap: Bitmap,
        fileNameToSave: String,
        context: Context
    ): File? { // File name like "image.png"
        //create a file to write bitmap data

        val file =
            File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "turnip_.jpeg")
//        var file: File? = null
        return try {
//            file = File(Environment.getExternalStorageDirectory().toString() +  Environment.DIRECTORY_DCIM + File.separator + fileNameToSave)
//            file.createNewFile()


            //Convert bitmap to byte array
            val bos = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 0, bos) // YOU can also save it in JPEG
            val bitmapdata = bos.toByteArray()

            //write the bytes in file
            val fos = FileOutputStream(file)
            fos.write(bitmapdata)
            fos.flush()
            fos.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            file // it will return null
        }
    }

    fun getFilePath(uri: Uri, context: Context): String? {
        var path: String? = null
        var cursor: Cursor? = context.contentResolver.query(uri, null, null, null, null)
        if (cursor != null) {
            cursor.moveToFirst()
            path = cursor.getString(cursor.getColumnIndex(MediaStore.Images.Media.DATA))
            cursor.close()
        }
        return path
    }
}