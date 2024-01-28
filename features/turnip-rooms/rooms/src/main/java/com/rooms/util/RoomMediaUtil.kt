package com.rooms.util

import android.content.ContentResolver
import android.content.Context
import android.database.Cursor
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.anggrayudi.storage.file.mimeType
import com.example.turnip_media_creator.view.AssetUtil
import com.example.turnip_media_creator.view.activity.MediaCreatorActivity
import com.rooms.network.data.roomChat.ChatImageUploadRequest
import gg.turnip.streamer.utils.Log
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream


object RoomMediaUtil {

    const val MAX_ZAP_IMAGE_SIZE = 5242880L

    fun getVideoDuration(context: Context, source: Uri): Long? {
        val retriever = MediaMetadataRetriever()
        retriever.setDataSource(context, source)
        val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
        retriever.release()
        return duration?.toLongOrNull()
    }

    fun getVideoResolution(context: Context, source: Uri): Pair<Int, Int>? {
        val retriever = MediaMetadataRetriever()
        retriever.setDataSource(context, source)
        val width: Int =
            Integer.valueOf(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH))
        val height: Int =
            Integer.valueOf(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT))
        return Pair(width, height)
    }

    fun getRequestBodyForChatImageUpload(
        context: Context,
        imageUri: Uri?,
        reason: String,
        roomId: String,
        clubId: String
    ): ChatImageUploadRequest? {
        try {
            imageUri?.let {
                val mimeType = context.contentResolver.getType(imageUri)
                val size = context.contentResolver.query(imageUri, null, null, null, null)
                    ?.use { cursor ->
                        val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                        cursor.moveToFirst()
                        cursor.getLong(sizeIndex)
                    }
                return ChatImageUploadRequest(mimeType ?: "", size ?: 1000, reason, roomId, clubId)
            }
        } catch (e: Exception) {
            Log.e("ImageUtil", "getRequestBodyForUpload: ${e.localizedMessage}", e)
        }
        return null
    }

    fun getRequestBodyForChatFileUpload(
        context: Context,
        filePath: String,
        reason: String,
        roomId: String,
        clubId: String
    ): ChatImageUploadRequest? {
        try {
            val file = File(filePath)
            val mimeType = file.mimeType
            val size = file.length()
            return ChatImageUploadRequest(mimeType ?: "", size, reason, roomId, clubId)
        } catch (e: Exception) {
            Log.e("ImageUtil", "getRequestBodyForUpload: ${e.localizedMessage}", e)
        }
        return null
    }


    fun getImageResolution(imageUri: Uri?, context: Context): Pair<Int, Int> {
        try {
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
            return Pair(imageWidth ?: 0, imageHeight ?: 0)

        } catch (e: Exception) {

        }
        return Pair(0, 0)
    }

    fun scaleBitmap(imageUri: Uri, maxBytes: Long, context: Context): File? {
        val input = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, imageUri))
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

        val resultingBitmap = Bitmap.createScaledBitmap(input, newWidthPx, newHeightPx, true)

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
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, bos) // YOU can also save it in JPEG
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

    fun bitmapToFileLocal(
        bitmap: Bitmap,
        fileNameToSave: String,
        context: Context
    ): File? { // File name like "image.png"

        //create a file to write bitmap data
        val file =
            File(AssetUtil.getZapFacesDirectory(context), "$fileNameToSave.jpeg")
        return try {
            //Convert bitmap to byte array
            val bos = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, bos) // YOU can also save it in JPEG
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


    fun getRealPathFromUri(contentUri: Uri, activity: Context): String? {
        var cursor: Cursor? = null
        try {
            val proj = arrayOf(MediaStore.Images.Media.DATA)
            cursor = activity.contentResolver.query(contentUri, proj, null, null, null)
            val column_index: Int = cursor!!.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
            cursor.moveToFirst()
            return cursor.getString(column_index)
        } catch (e: Exception) {
            android.util.Log.e(MediaCreatorActivity.TAG, "getRealPathFromUri: ", e)
        } finally {
            cursor?.close()
        }
        return contentUri.path
    }

    public fun getFileMimeType(uri: String?, context: Context): String {
        var mimeType : String? = null
        val cr: ContentResolver = context.contentResolver
        val fileUri = uri?.toUri()
        fileUri?.let {
            mimeType = cr.getType(it)
            if (mimeType.isNullOrEmpty()) {
                mimeType=   MimeTypeMap.getSingleton().getMimeTypeFromExtension(File(uri).extension).toString()
            }
        }
        return mimeType?:"unknown"
    }

    public fun getFileSize(uri: Uri?, context: Context): Long {
        var fileSize = MAX_ZAP_IMAGE_SIZE
        uri?.let {
            val cursor = context.contentResolver.query(uri, null, null, null, null)
            cursor?.let { cursor ->
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                cursor.moveToFirst()
                fileSize = cursor.getLong(sizeIndex)
            }
        }
        return fileSize
    }
}