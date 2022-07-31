package gg.turnip.realtime.firebaseDatabase.data

import androidx.annotation.Keep

@Keep
data class RoomChatSettings(val slowModeChatInterval: Int = 0, val privilegedChat : Boolean = false, val linksAllowed : Boolean= true, val status: String = "")
