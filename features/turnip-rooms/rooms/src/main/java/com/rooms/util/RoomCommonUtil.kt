package com.rooms.util

import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import com.rooms.network.data.clubsettings.ClubImageUploadUrlRequest
import com.rooms.network.data.roomChat.ChatImageUploadRequest
import com.rooms.network.data.roomsettings.RoomImageUploadUrlRequest
import gg.turnip.streamer.BuildConfig
import gg.turnip.streamer.utils.Config
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.Prefs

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

    fun getScopeURLYoutube(): String {
        return if(BuildConfig.DEBUG && false) "https://accounts.google.com/o/oauth2/v2/auth?access_type=offline&scope=https%3A%2F%2Fwww.googleapis.com%2Fauth%2Fyoutube.readonly%20https%3A%2F%2Fwww.googleapis.com%2Fauth%2Fuserinfo.email%20https%3A%2F%2Fwww.googleapis.com%2Fauth%2Fuserinfo.profile&response_type=code&client_id=980128397010-p88ejh3u65bv4qs7gcqelp04024ve1p9.apps.googleusercontent.com&redirect_uri=https%3A%2F%2Ffortnite.turnip.gg%2Fapi%2Fv1%2Foauth%2Fredirect%2Fgoogle&prompt=consent" else
            "https://accounts.google.com/o/oauth2/v2/auth?access_type=offline&scope=https%3A%2F%2Fwww.googleapis.com%2Fauth%2Fyoutube.readonly%20https%3A%2F%2Fwww.googleapis.com%2Fauth%2Fuserinfo.email%20https%3A%2F%2Fwww.googleapis.com%2Fauth%2Fuserinfo.profile&response_type=code&client_id=980128397010-p88ejh3u65bv4qs7gcqelp04024ve1p9.apps.googleusercontent.com&redirect_uri=https%3A%2F%2Fasphalt.turnip.gg%2Fapi%2Fv1%2Foauth%2Fredirect%2Fgoogle&prompt=consent"        }
}