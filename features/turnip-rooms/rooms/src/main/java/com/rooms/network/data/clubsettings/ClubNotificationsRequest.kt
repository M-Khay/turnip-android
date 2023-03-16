package com.rooms.network.data.clubsettings

import androidx.annotation.Keep

@Keep
data class ClubNotificationsRequest(val subscriptionType : String)

@Keep
enum class NotificationType(subscriptionType : String) {
    always("always"),
    sometimes("sometimes"),
    never("never")
}