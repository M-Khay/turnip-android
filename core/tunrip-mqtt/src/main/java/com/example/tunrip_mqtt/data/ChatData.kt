package com.example.tunrip_mqtt.data

import androidx.annotation.Keep
import com.example.tunrip_mqtt.PLATFORM
import com.example.tunrip_mqtt.VERSION

@Keep
data class ChatData(val type: ChatUpdateType,
                    val userId: String?,
                    val profileId: String?,
                    val displayName: String?,
                    val profilePic: String?,
                    val requestId: String?,
                    val role: String?,
                    val payload: ChatPayload,
                    val clientTimestamp: Long = System.currentTimeMillis(),
                    val v: String = VERSION,
                    val platform: String = PLATFORM
) {
    companion object {
        enum class ChatUpdateType {
            TEXT,
            IMAGE,
            VIDEO,
            FILE,
            REACTION,
            DELETE,
            EDIT,
            UNKNOWN
        }
    }
}

@Keep
data class ChatPayload(val messageId: String,
                       val reaction: String?,
                       val primaryUrl: String?,
                       val thumbnailUrl: String?,
                       val duration: String?,
                       val format: String?,
                       val text: String?,
                       val replyTo: ReplyMessage?
)

@Keep
data class ReplyMessage(
    val messageId: String,
    val profileId: String,
    val userId: String?,
    val messageText: String?,
    val displayName: String?,
    val profilePic: String?,
    val role: String?
)