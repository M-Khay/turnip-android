package com.rooms.util

import com.example.remote_configs.TurnipRemoteConfigs
import com.example.remote_configs.impl.TurnipRemoteConfigsApi
import gg.turnip.platform.TurnipPlatformApiImpl

object RoomRemoteConfigHelper {

    private val remoteConfigs : TurnipRemoteConfigs? = TurnipPlatformApiImpl.getApp().getAPI(TurnipRemoteConfigsApi::class.java)?.getConfigs()

    fun getBoolean(key:String) : Boolean? = remoteConfigs?.getBoolean(key)

    fun getString(key: String) : String? = remoteConfigs?.getString(key)

    fun getLong(key: String) : Long? = remoteConfigs?.getLong(key)

    fun getDouble(key: String) : Double? = remoteConfigs?.getDouble(key)

}

const val KEY_ROOM_ANNOUNCEMENT = "room_announcement"
const val KEY_ROOM_ANNOUNCEMENT_TITLE = "room_announcement_title"
const val KEY_ROOM_ANNOUNCEMENT_TYPE = "room_announcement_type"
const val KEY_AUDIO_ROOM_CHAT_TEXT_MAX_COUNT = "audio_room_chat_text_max_count"
const val KEY_CHAT_ROOM_CHAT_TEXT_MAX_COUNT = "chat_room_chat_text_max_count"
const val KEY_AUDIO_ROOM_CAPTION_TEXT_MAX_COUNT = "audio_room_caption_text_max_count"
const val KEY_CHAT_ROOM_CAPTION_TEXT_MAX_COUNT = "chat_room_caption_text_max_count"
const val KEY_SAME_CHAT_TIMEOUT = "same_chat_timeout"
const val KEY_ROOM_MEMBER_MAX_ITEMS = "room_max_member_items"
const val KEY_ROOM_MIN_ITEMS = "room_min_items"
const val CLUB_STATS_THRESHOLD = "club_stats_threshold"
const val HAND_RAISED_MAX_COUNT = "hand_raised_sheet_max_count"
const val ROOM_HEARTBEAT_INTERVAL = "room_heart_beat_interval"
const val ZAP_CREATION_DEFAULT_FLOW = "default_page_for_zap_creation_flow"
const val RECOMMENDED_PROFILE_AGGREGATE_AFTER_INDEX = "suggested_profiles_max_count"
const val RECOMMENDED_PROFILE_FEED_INDEXES = "suggested_profiles_feed_positions"
const val EXPLORE_WIDGET_FEED_INDEX = "explore_widget_feed_position"
const val USER_INTEREST_WIDGET_EXPLORE_FEED_INDEX = "interest_widget_explore_feed_position"
const val USER_INTEREST_WIDGET_IMPRESSION_COUNT = "user_interest_widget_impression_count"
const val USER_SELECTED_INTEREST_COUNT_CAP = "user_selected_interest_count_cap"
const val USER_INTEREST_WIDGET_CLICK_COUNT = "user_interest_widget_click_count"
const val ZAP_SEEN_THRESHOLD = "zap_seen_marker_time_threshold"
const val SHARE_INVITE_MESSAGE = "share_invite_message_template"
const val MY_PROFILE_LINK_PLACEHOLDER = "<my-profile-link>"
