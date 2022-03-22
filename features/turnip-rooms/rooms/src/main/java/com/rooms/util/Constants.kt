package com.rooms.util

import gg.turnip.streamer.utils.AuthUtils
import gg.turnip.streamer.utils.Prefs

object Constants {
    const val ROOM_SUBSCRIBE_CHANNEL = "room_subscribe_channel"
    const val ROOM_ANNOUNCEMENT = "room_announcement"
    const val DONATION_NEW_BADGE = "donation_new_badge"
}

object Analytics {

    const val OPEN_ANNOUNCEMENT = "Opened Announcement BottomSheet Stream"
    const val DRAW_ANNOUNCEMENT = "Created Announcement View for Stream"
    const val RUN_CLUBS_OPEN_ANNOUNCEMENT = "Run clubs open announcement"

    const val FA_START_ROOM = "START_ROOM"
    const val FA_ENTER_ROOM = "ENTER_ROOM"
    const val FA_ENTER_AUDIO_LOBBY = "ENTER_AUDIO_LOBBY"
    const val FA_LEAVE_ROOM = "LEAVE_ROOM"

    const val TA_OPEN_CLUB = "open_club"
    const val TA_ENTER_AUDIO_LOBBY_V2 = "enter_audio_lobby"
    const val TA_LEAVE_AUDIO_LOBBY = "leave_audio_lobby"
    const val TA_OPEN_CHAT_AUDIOROOM = "open_chat_audioroom"
    const val TA_ENTER_CHATROOM = "enter_chatroom"
    const val TA_LEAVE_CHATROOM = "leave_chatroom"

}


object Coachmark {

    const val COACHMARK_1_ROOM_ONBOARDING = "coachmark_1_room_onboarding"
    const val COACHMARK_2_AUDIO_ISSUES = "coachmark_3_audio_issues"

    fun showCoachmark(coachMarkName: String): Boolean {
        val isuserLoggedIn = AuthUtils.isUserTokenPresent()
        val toShow = Prefs.getBoolean(coachMarkName, false).not() && isuserLoggedIn
        if (toShow)
            Prefs.putBoolean(coachMarkName, true)
        return toShow
    }

}