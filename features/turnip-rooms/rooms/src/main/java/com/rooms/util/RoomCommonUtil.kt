package com.rooms.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.rooms.network.data.clubsettings.ClubImageUploadUrlRequest
import com.rooms.network.data.roomChat.ChatImageUploadRequest
import com.rooms.network.data.roomsettings.RoomImageUploadUrlRequest
import gg.turnip.streamer.utils.Log

object RoomCommonUtil {

    open fun getFormattedCount(count: Long): String? {
        if (count < 1000) return "" + count
        val exp = (Math.log(count.toDouble()) / Math.log(1000.0)).toInt()
        return String.format(
            "%.1f %c",
            count / Math.pow(1000.0, exp.toDouble()),
            "kMGTPE"[exp - 1]
        )
    }

    fun getRequestBodyForRoomImageUpload(
        context: Context,
        imageUri: Uri?,
        reason: String,
        roomId: String,
    ): RoomImageUploadUrlRequest? {
        try {
            imageUri?.let {
                val mimeType = context.contentResolver.getType(imageUri)
                val size = context.contentResolver.query(imageUri, null, null, null, null)
                    ?.use { cursor ->
                        val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                        cursor.moveToFirst()
                        cursor.getLong(sizeIndex)
                    }
                return RoomImageUploadUrlRequest(mimeType ?: "", size ?: 1000, reason, roomId)
            }
        } catch (e: Exception) {
            Log.e("ImageUtil", "getRequestBodyForUpload: ${e.localizedMessage}", e)
        }
        return null
    }
    fun getRequestBodyForClubImageUpload(
        context: Context,
        imageUri: Uri?,
        reason: String,
        clubId: String?
    ): ClubImageUploadUrlRequest? {
        try {
            imageUri?.let {
                val mimeType = context.contentResolver.getType(imageUri)
                val size = context.contentResolver.query(imageUri, null, null, null, null)
                    ?.use { cursor ->
                        val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                        cursor.moveToFirst()
                        cursor.getLong(sizeIndex)
                    }
                return ClubImageUploadUrlRequest(mimeType ?: "", size ?: 1000, reason, clubId?:"")
            }
        } catch (e: Exception) {
            Log.e("ImageUtil", "getRequestBodyForUpload: ${e.localizedMessage}", e)
        }
        return null
    }

}