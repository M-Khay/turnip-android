package com.rooms.network.data.clubsettings

import androidx.annotation.Keep

@Keep
data class ClubNotificationsRequest(val subscriptionType : String)

enum class NotificationType(subscriptionType : String) {
    ALWAYS("always"),
    SOMETIMES("sometimes"),
    NEVER("never")
}