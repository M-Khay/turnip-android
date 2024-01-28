package com.rooms.network.remote

import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers


object ApiConstant {

    //endpoints
    const val ROOMS_LIST = "api/v2/rooms"
    const val ROOMS_HOME = "/api/v3/rooms/home"
    const val PERSONAL_ROOMS_LIST = "api/v1/rooms/personal"
    const val INVITE_DETAILS = "api/v1/invites/{inviteCode}"

    const val JOIN_ROOM = "api/v1/rooms/join/{inviteCode}"
    const val JOIN_CLUB = "api/v1/clubs/join/{inviteCode}"

    const val ROOM_DETAILS = "api/v2/rooms/{roomId}"
    const val CLUB_DETAILS = "api/v1/clubs/{clubId}"
    const val CREATE_NEW_ROOM = "api/v1/rooms/"
    const val CREATE_NEW_CLUB = "api/v1/clubs/"

    const val ROOM_MEMBER_LIST = "/api/v1/rooms/{roomId}/members"
    const val CLUB_MEMBER_LIST = "/api/v1/clubs/{clubId}/members"

    const val REMOVE_USER_FROM_ROOM = "/api/v1/rooms/{roomId}/members/{userId}"
    const val BAN_USER_FROM_ROOM = "/api/v1/rooms/{roomId}/members/{userId}/ban"
    const val REMOVE_USER_FROM_CLUB = "/api/v1/clubs/{clubId}/members/{userId}"

    const val MUTE_MEMBER = "/api/v1/rooms/{roomId}/members/{memberId}/mute"

    const val UPDATE_ROOM_DETAILS = "/api/v1/rooms/{roomId}"
    const val UPDATE_CLUB_DETAILS = "/api/v1/clubs/{clubId}"

    const val DELETE_ROOM = "/api/v1/rooms/{roomId}"
    const val DELETE_CLUB = "/api/v1/clubs/{clubId}"
    const val LEAVE_CLUB = "/api/v1/clubs/{clubId}/leave"

    const val CREATE_ROOM_REGISTRATION = "api/v1/rooms/{roomId}/registration"
    const val CREATE_ORDER = "api/v1/order/"
    const val REPORT_USER = "api/v1/rooms/{roomId}/members/{memberId}/report"
    const val REGISTRATION_FIELDS = "api/v1/rooms/registrationDefault"
    const val CLUB_ROLE = "/api/v1/clubs/{clubId}/members/{memberId}/roles"
    const val AUDIO_ROOM_ROLE = "/api/v1/rooms/{roomId}/members/{memberId}/publisher"
    const val GET_DONATION = "api/v1/rooms/{id}/donations"
    const val ENABLE_DONATION = "api/v1/rooms/{roomId}/donations"
    const val RAISE_HAND = "/api/v1/rooms/{roomId}/raise_hand"
    const val UPDATE_ROOM_REACTION = "/api/v1/rooms/{roomId}/interaction"
    const val CREATE_WATCH_PARTY = "/api/v1/rooms/{roomId}/watchParty"
    const val GET_UPLOAD_URL = "/api/v1/uploadUrl"
    const val GET_AUDIT_LOGS_ROOM = "/api/v1/rooms/{roomId}/activityLog"
    const val GET_AUDIT_LOGS_CLUB = "/api/v1/clubs/{clubId}/activityLog"
    const val END_ROOM = "/api/v1/rooms/{roomId}/end"
    const val GET_ROOM_STATS = "/api/v1/rooms/{roomId}/stats"

    const val ADD_POLL = "/api/v1/poll"
    const val SUBMIT_POLL_RESPONSE = "/api/v1/poll/submit"
    const val END_POLL = "/api/v1/poll/{pollId}/end"
    const val GET_POLL_SUMMARY = "/api/v1/poll/{pollId}/summary"
    const val DELETE_POLL = "/api/v1/poll/{pollId}"

    const val GET_ALL_ZAP_FOR_PROFILE = "/api/v2/clubs/{clubId}/zaps"
    const val GET_ALL_ZAP_HOME = "/api/v4/zaps/feed/friends"
    const val GET_ALL_ZAP_EXPLORE = "api/v4/zaps/feed/explore"
    const val GET_PROFILE_LIST_FOR_SEARCH_TEXT = "api/v1/search/profile"
    const val GET_ALL_ZAP_OPEN_EXPLORE = "api/v1/zaps/feed/open/explore"
    const val GET_ALL_ZAP_BACK_FOR_ZAP = "/api/v1/zaps/{zapId}/zapbacks"
    const val GET_ALL_ZAP_FOR_ID = "/api/v3/zaps/{zapId}/zapbacks"
    const val GET_ALL_ZAP_IN_DEPTH_OF_ZAP = "/api/v1/zaps/{zapId}/parents"
    const val GET_ALL_REACTIONS_ON_ZAP = "/api/v1/zaps/{zapId}/reaction"
    const val POST_ZAP_REACTION = "/api/v1/zaps/{zapId}/reaction"
    const val REMOVE_RECOMMEND_ZAP= "/api/v1/recommendations/block/{profileId}"
    const val REMOVE_RECOMMEND_ZAP_CHAIN= "/api/v1/zaps/chain/cross"
    const val GET_RECOMMEND_PROFILE_FOR_FOLLOW= "/api/v1/recommendations/suggested"
    const val GET_ALL_INTEREST_LIST= "/api/v1/topics"
    const val SET_USER_INTEREST_LIST= "/api/v1/clubs/topics"
    const val DELETE_ZAP = "/api/v1/zaps/{zapId}"
    const val POST_ZAP_BACK = "/api/v1/zaps"
    const val POST_NEW_ZAP = "/api/v1/zaps"

    const val UPDATE_CLUB_NOTIFICATION  = "/api/v1/clubs/{clubId}/subscribe"

    const val GOOGLE_AUTH = "api/v1/oauth/callback/google"
    const val FACEBOOK_AUTH = "api/v1/oauth/callback/facebook"

    const val ROOM_REGISTRATION_DETAILS = "/api/v1/rooms/{roomId}/registration/responses"

    const val GET_MY_CLUBS = "/api/v1/clubs/myClubs"
    const val FOLLOW_CLUB = "/api/v1/clubs/{clubId}/follow"

    const val GET_ALL_NOTIFICATIONS = "/api/v1/inapp"

    const val GET_FOLLOWERS = "/api/v1/clubs/{clubId}/followers"
    const val GET_FOLLOWING = "/api/v1/clubs/{clubId}/following"

    const val GET_STICKERS = "/api/v1/stickers"
    const val GET_OVERLAYS = "/api/v1/overlays"
    const val GET_REACTIONS = "/api/v1/reactions"
    const val GET_ZAP_STATUS = "/api/v1/zaps/{zapId}/state"
    const val GET_FOLLOW_REQUESTS = "/api/v1/clubs/{clubId}/follow/requests"
    const val POST_FOLLOW_ACTION = "/api/v1/clubs/follow/action"
    const val GET_FRIENDS_RECOMMENDED = "/api/v1/clubs/friends/recommended"
    const val ADD_BESTIES = "/api/v1/clubs/friends/besties"
    const val INVITE_CONTACT_LIST = "/api/v1/contact/invite"
    const val INVITE_ALL = "/api/v1/contact/invite/all"
    const val MARK_INVITED = "/api/v1/contact/invite"
    const val GET_TAG_FEED_DETAILS = "/api/v1/zaps/feed/tag/{tagId}/details"
    const val GET_TAG_FEED = "/api/v1/zaps/feed/tag/{tagId}"
    const val POST_AI_ZAP = "/api/v1/zaps/ai"


    val context = Dispatchers.IO + CoroutineExceptionHandler { _, t ->
        t.printStackTrace()
    }

}
