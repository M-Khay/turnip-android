package com.rooms.ui.zap.data

import androidx.annotation.Keep

@Keep
enum class AppDeepLinks(val basePath : String) {
    OPEN_ZAP("turnipgg://zaps/"), // this condition should be modified to be more specific like "turnipgg://zaps/open"
    // cuz otherwise in our check  in BaseZapFramgment OpenAnyDeepLink this condition is true for zaps that have deeplink for  OPEN_SHARED_ZAP_BOTTOMSHEET and OPEN_CREATE_ZAP
    OPEN_PROFILE("turnipgg://profiles/"),
    OPEN_ROOM("turnipgg://rooms/"),
    OPEN_REQUEST_PAGE("turnipgg://pages/requests"),
    OPEN_CREATE_ZAP("turnipgg://zaps/create"),
    OPEN_IN_APP("turnipgg://pages/inapp"),
    OPEN_SEARCH("turnipgg://pages/search"),
    OPEN_FRIENDS_FEED("turnipgg://pages/feed/friends"),
    OPEN_EXPLORE_FEED("turnipgg://pages/feed/explore"),
    OPEN_FOLLOW_RECOMMENDATIONS("turnipgg://pages/recommendations"),
    OPEN_EDIT_PROFILE_SCREEN("turnipgg://profiles/edit"),
    OPEN_FOLLOWING("turnipgg://profiles/following"),
    OPEN_FOLLOWERS_LIST("turnipgg://profiles/followers"),
    OPEN_INVITE_PAGE("turnipgg://pages/invite"),
    OPEN_TAG_FEED("turnipgg://pages/feed"),
    OPEN_AI_ZAP("turnipgg://zaps/aicovers"),
    OPEN_SHARED_ZAP_DETAILS("turnipgg://zaps/"),
    OPEN_SHARED_ZAP_BOTTOMSHEET("turnipgg://zaps/share"),
}
