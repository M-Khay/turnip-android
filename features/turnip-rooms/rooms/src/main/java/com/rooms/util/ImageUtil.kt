package com.rooms.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.rooms.network.data.roomChat.ChatImageUploadRequest
import gg.turnip.streamer.network.data.overlay.GetOverlayUrlRequestBody
import gg.turnip.streamer.utils.Log

object ImageUtil {

    fun getRequestBodyForChatImageUpload(context: Context, imageUri: Uri, reason : String, roomId: String, clubId: String) : ChatImageUploadRequest? {
        try {
            val mimeType = context.contentResolver.getType(imageUri)
            val size = context.contentResolver.query(imageUri, null, null, null, null)
                ?.use { cursor ->
                    val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                    cursor.moveToFirst()
                    cursor.getLong(sizeIndex)
                }
            return ChatImageUploadRequest(mimeType?:"", size?:1000,reason , roomId, clubId)
        } catch (e : java.lang.Exception) {
            Log.e("ImageUtil", "getRequestBodyForUpload: ${e.localizedMessage}",e )
        }
        return null
    }

}