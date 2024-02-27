package com.rooms.util

import gg.turnip.auth.util.AuthUtils
import gg.turnip.auth.util.Prefs

object Constants {
    const val ROOM_SUBSCRIBE_CHANNEL = "room_subscribe_channel"
    const val ROOM_ANNOUNCEMENT = "room_announcement"
    const val DONATION_NEW_BADGE = "donation_new_badge"
    const val SILENTLY_JOIN_INVITE_LINK = "silently_join_invite_link"
    const val INVITE_LINK_CODE = "invite_code_link"
    const val IS_CLUB_INVITE = "is_club_invite"
    const val ROOM_INFO_FIRST_VISIT = "room_info_first_Visit"
    const val PRIMARY_CLUB_TOKEN = "primary_club_token"
    const val REFERRER_USER = "ref_user"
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

    const val TA_SEND_TEXT_CHAT_AUDIOROOM = "send_text_chat_audioroom"
    const val TA_SEND_TEXT_CHAT_CHATROOM = "send_text_chat_chatroom"
    const val TA_SEND_IMAGE_CHAT_AUDIOROOM = "send_image_chat_audioroom"
    const val TA_SEND_IMAGE_CHAT_CHATROOM = "send_image_chat_chatroom"
    const val TA_SAVE_IMAGE_AUDIOROOM = "save_image_audioroom"
    const val TA_SAVE_IMAGE_CHATROOM = "save_image_chatroom"
    const val TA_SEND_REPLY_CHAT_AUDIOROOM = "send_reply_chat_audioroom"
    const val TA_SEND_REPLY_CHAT_CHATROOM = "send_reply_chat_chatroom"
    const val TA_SEND_DISMISS_REPLY_AUDIOROOM = "send_dismiss_reply_audioroom"
    const val TA_SEND_DISMISS_REPLY_CHATROOM = "send_dismiss_reply_chatroom"
    const val TA_SEND_CLICK_SCROLL_TO_BOTTOM = "click_scrolltobottom"
    const val TA_DOWNLOAD_FILE_AUDIOROOM = "download_file_audioroom"
    const val TA_DOWNLOAD_FILE_CHATROOM = "download_file_chatroom"
    const val TA_SEND_FILE_AUDIOROOM = "send_file_audioroom"
    const val TA_SEND_FILE_CHATROOM = "send_file_chatroom"
    const val TA_VIEW_FILE_AUDIOROOM = "view_file_audioroom"
    const val TA_VIEW_FILE_CHATROOM = "view_file_chatroom"
    const val TA_RAISE_HAND_EVENT = "raise_hand"
    const val TA_LOWER_HAND_EVENT = "lower_hand"

    const val TA_ADD_CHAT_REACTION_AUDIO_ROOM = "add_chat_reaction_audioroom"
    const val TA_ADD_CHAT_REACTION_CHAT_ROOM = "add_chat_reaction_chatroom"
    const val TA_VIEW_CHAT_REACTION_AUDIO_ROOM = "view_chat_reaction_audioroom"
    const val TA_VIEW_CHAT_REACTION_CHAT_ROOM = "view_chat_reaction_chatroom"

    const val TA_VIEW_AUDIO_ROOM_CARD_HOME = "view_audio_room_card_home"
    const val TA_VIEW_AUDIO_ROOM_CARD_CLUB = "view_audio_room_card_club"
    const val TA_VIEW_CHAT_ROOM_CARD_HOME = "view_chat_room_card_home"
    const val TA_VIEW_CHAT_ROOM_CARD_CLUB = "view_chat_room_card_club"

    const val TA_CLICK_AUDIO_ROOM_CARD_HOME = "click_audio_room_card_home"
    const val TA_CLICK_AUDIO_ROOM_CARD_CLUB = "click_audio_room_card_club"
    const val TA_CLICK_CHAT_ROOM_CARD_HOME = "click_chat_room_card_home"
    const val TA_CLICK_CHAT_ROOM_CARD_CLUB = "click_chat_room_card_club"

    const val TA_SHARE_AUDIO_ROOM_CARD_HOME = "share_audio_room_card_home"
    const val TA_SHARE_AUDIO_ROOM_CARD_CLUB = "share_audio_room_card_club"
    const val TA_SHARE_CHAT_ROOM_CARD_HOME = "share_chat_room_card_home"
    const val TA_SHARE_CHAT_ROOM_CARD_CLUB = "share_chat_room_card_club"

    const val TA_CLICK_CLUB_ICON_HOME = "click_club_icon_home"
    const val TA_VIEW_CLUB_ICON_HOME = "view_club_icon_home"

    const val TRACK_POLL_CARD_HOME = "view_poll_card_home"
    const val TRACK_POLL_CARD_VOTE = "vote_poll_card_home"
    const val TRACK_POLL_CARD_CLICK = "click_poll_card_home"
    const val TRACK_POLL_CARD_SHARE = "click_share_poll_card_home"

    const val TRACK_VIEW_PROFILE_FEED = "view_profile_page"
    const val TRACK_VIEW_NOTIFICATIONS = "view_notifications_page"
    const val TRACK_VIEW_FOLLOW_REQUEST = "view_all_follow_requests_page"

    const val TRACK_CREATE_NEW_ZAP= "click_create_zap"
    const val TRACK_POST_NEW_ZAP= "post_zap"
    const val ZAP_CLICK_ADD_REACTION= "click_add_reaction"
    const val ZAP_ADD_REACTION= "add_reaction"
    const val ZAP_CLICK_VIEW_REACTION= "view_reactions"
    const val ZAP_ADD_ZAPBACK= "click_zapback"
    const val ZAP_PERMISSION_PN_ALLOW= "permission_pn_allow"
    const val ZAP_PERMISSION_PN_DENY= "permission_pn_deny"
    const val TRACK_ZAP_VIEW = "view_zap"
    const val TRACK_TAKE_SCREENSHOT = "take_screenshot"
    const val TRACK_VIEW_WIDGET = "view_widget"
    const val TRACK_CLICK_WIDGET = "click_widget"
    const val TRACK_DISMISS_WIDGET = "dismiss_widget"
    const val CLICK_CROSS_BUTTON = "click_cross_button"
    const val CLICK_DONE_BUTTON = "click_done_button"
    const val TRACK_INTEREST_DETAILS = "interest_details"
    const val TRACK_VIEW_ZAP_DETAIL = "view_zap_details_page"
    const val TRACK_VIEW_SEARCH_PAGE = "view_search_page"
    const val TRACK_VIEW_FOLLOW_RECOMMENDATION_PAGE = "view_follow_recommendations_page"
    const val TRACK_SEARCH_PAGE = "search_page"
    const val TRACK_VIEW_CLUBS_PAGE = "view_clubs_page"
    const val TRACK_CLUBS_PAGE = "clubs_page"
    const val TRACK_FOLLOW_RECOMMENDATION_PAGE = "follow_recommendations_page"
    const val TRACK_CLICK_CREATE_ZAP = "click_create_zap"
    const val TRACK_VIEW_FRIENDS_FEED = "view_friends_feed"
    const val TRACK_VIEW_EXPLORE_FEED = "view_explore_feed"
    const val EXPLORE_WIDGET = "explore_redirect"
    const val TRACK_CLICK_POST_ZAP = "click_post_zap"
    const val VIEW_CACHED_FRIENDS_FEED = "view_cached_friends_feed"
    const val VIEW_CACHED_EXPLORE_FEED = "view_cached_explore_feed"
    const val TRACK_CLICK_RETRY_POST_ZAP = "click_retry_post_zap"
    const val TRACK_PAGE_VIEW = "page_view"
    const val TRACK_CLICK_PN = "click_pn"
    const val TRACK_RECEIVE_PN = "receive_pn"
    const val TRACK_CLICK_ZAP_CTA = "click_cta"
    const val TRACK_CLICK_FOLLOW = "click_follow"
    const val TRACK_CLICK_UNFOLLOW = "click_unfollow"
    const val TRACK_FOLLOW = "follow"
    const val TRACK_UNFOLLOW = "unfollow"
    const val TRACK_CLICK_FOLLOW_CONFIRM = "confirm_follow_request"
    const val TRACK_CLICK_FOLLOW_REJECT = "reject_follow_request"
    const val TRACK_VIEW_ONBOARDING_BESTIE_PAGE = "view_onboarding_bestie_page"
    const val TRACK_VIEW_INVITE_PAGE = "view_invite_page"
    const val TRACK_VIEW_ONBOARDING_FOLLOW_PAGE = "view_onboarding_follow_profiles_page"
    const val TRACK_VIEW_CONTACT_PERMISSION_DENIED_PAGE = "view_onboarding_contact_permission_denied_page"
    const val TRACK_VIEW_SHARING_PAGE = "view_sharing_page"
    const val TRACK_VIEW_CONTACT_SYNC_PAGE = "view_onboarding_contact_sync_page"
    const val TRACK_VIEW_ALL_FOLLOW_REQ = "view_all_follow_requests_page"
    const val TRACK_SHOW_NO_INTERNET_TOAST = "show_no_internet_toast"


}

object AnalyticsProperties {

    const val TA_PROPERTY_REACTION_DOUBLE_TAP = "double_tap"
    const val TA_PROPERTY_REACTION_EMOJI_CLICK = "emoji_click"
    const val TA_PROPERTY_REACTION_REACT_BUTTON = "react_button"

    //attrs
    const val PROPERTY_CLUB_ID =  "club_id"
    const val PROPERTY_ROOM_ID =  "room_id"
    const val PROPERTY_STATE = "state"
    const val PROPERTY_POLL_ID = "poll_id"
    const val PROPERTY_VOTED_STATUS = "voted_status"
    const val PROPERTY_INDEX = "index"
    const val PROPERTY_POSITION = "position"


    const val PROPERTY_VALUE_SIGNED_IN = "signed_in"
    const val PROPERTY_VALUE_SIGNED_OUT = "signed_out"
    const val PROPERTY_VALUE_VOTED = "voted"
    const val PROPERTY_VALUE_NOT_VOTED = "not_voted"
}


object Coachmark {

    const val COACHMARK_1_ROOM_ONBOARDING = "coachmark_1_room_onboarding"
    const val COACHMARK_2_AUDIO_ISSUES = "coachmark_3_audio_issues"
    const val COACHMARK_CLUB_NOTIFICATIONS = "coachmark_club_notifications"
    const val COACHMARK_CLUB_PROFILE_HOME = "coachmark_club_profile_home"
    const val COACHMARK_CLUB_PROFILE_SETTINGS = "coachmark_club_profile_club"

    fun showCoachmark(coachMarkName: String): Boolean {
        val isuserLoggedIn = AuthUtils.isUserTokenPresent()
        val toShow = Prefs.getBoolean(coachMarkName, false).not() && isuserLoggedIn
        if (toShow)
            Prefs.putBoolean(coachMarkName, true)
        return toShow
    }

}