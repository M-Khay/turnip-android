package gg.turnip.streamer.utils

import android.os.Build
import gg.turnip.auth.util.AuthUtils
import gg.turnip.auth.util.Prefs
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers

object Constants {

    const val GCD_CALL_BACK_RECEIVED = "gcd_callback_received"
    const val GCD_DATA_EMPTY = "gcd_data_empty"
    const val CONVERSION_DATA = "CONVERSION_DATA"
    const val APPSFLYER_ACQUISITION_DATA = "appsflyer_acquisition_data"
    const val HAS_SET_ACQUISITION_DATA_ON_MIXPANEL = "has_set_acquistion_data_on_mixpaenl"
    const val APPSFLYER_GCD_RESPONSE = "appsflyer_gcd_response"
    const val APPSFLYER_START_CALLED = "appsflyer_start_called"
    const val APPSFLYER_ID_EVENT = "appsflyer_id_event"
    const val APPSFLYER_ERROR_EVENT = "appsflyer_error_event"
    const val TOOLTIP_TEXT = "tooltip_text"
    const val SHOW_ADDITIONAL_PERMISSION_FOR_MI = "show_additional_permission_for_mi"

    const val UPDATE_VERSION_CODE = "update_versionCode"
    const val ACCESS_TOKEN = "access_token"
    const val SELECTED_PACKAGE_NAME = "selectedGamePackageName"
    const val USER_ID = "user_id"
    const val USER_IP_ADDRESS = "ip_address"
    const val FIRST_NAME = "first_name"
    const val LAST_NAME = "last_name"
    const val USER_NAME = "user_name"
    const val PROFILE_PIC = "profile_pic_url"
    const val STREAMING_ACCOUNTS = "streaming_accounts"
    const val EMAILID = "email"
    const val FB_AUTH_TOKEN = "fb_auth_token"
    const val YOUTUBE_AUTH_TOKEN = "youtube_auth_token"
    const val IS_FIRST_TIME_USER = "isFirstTimeUser"
    const val SHOULD_OPEN_INFOBAR_SETTINGS = "shouldOpenInfoBarSetting"
    const val STREAM_LIVE = "Stream Live"
    const val RECORDING_ACTIVE = "Recording Active"
    const val TWITCH_URI_PATH = "/twitchOauthRedirect"
    const val YT_URI_PATH = "/googleOauthRedirect"

    const val OPT_IN_ZAP = "optInZap"

    val YT_LOGIN_API: String
        get() = Config.getURL(Config.API.YT_LOGIN)

    val TWITCH_LOGIN_API: String
        get() = Config.getURL(Config.API.TWITCH_LOGIN)

    const val TURNIP_CONTACT_EMAIL = "hello@turnip.gg"
    const val TURNIP_SUPPORT_EMAIL = "support@turnip.gg"
    const val TURNIP_PRIVACY_URL = "https://turnip.gg/privacy/"
    const val TURNIP_TERMS_AND_CONDITIONS_URL = "https://turnip.gg/terms/"

    const val IS_STREAM_END = "isStreamEnd"


    const val STREAM_SETUP = "Stream Setup"
    const val AUDIO_ROOMS = "Audio Rooms"
    const val HOME = "Home"
    const val HOME_SCREEN = "streamer_home"
    const val PROP_HOME_SCREEN = "Streamer Home"
    const val GAME_SELECTION = "game_selection"
    const val PROP_GAME_SELECTION = "Game Selection"
    const val STREAM_DESCRIPTION = "stream_description"
    const val PROP_STREAM_DESCRIPTION = "Stream Description"
    const val PROP_AUDIO_ROOMS_LIST = "Rooms List"
    const val STREAM_SETTINGS = "stream_settings"
    const val PROP_STREAM_SETTINGS = "Stream Settings"
    const val STREAM_PREVIEW = "stream_preview"
    const val PROP_STREAM_PREVIEW = "Stream Preview"
    const val STREAMING = "Streaming"
    const val PROP_STREAMING = "Stream"
    const val START_STREAMING = "pre_streaming"
    const val END_STREAMING = "end_stream "
    const val PROP_END_STREAMING = "End Stream "
    const val PROP_START_STREAMING = "Pre Stream (Bubble)"
    const val DURING_STREAM = "streaming"
    const val PROFILE = "Profile"
    const val PROP_PROFILE = "Profile"
    const val CHAT_SCREEN = "chats_screen"
    const val PROP_CHAT_SCREEN = "Chats Screen"

    const val DONATIONS_SCREEN = "chats_screen"
    const val PROP_DONATIONS_SCREEN = "Donations Screen"
    const val EFFECTS_SCREEN = "effects_screen"
    const val PROP_EFFECTS_SCREEN = "Effects Screen"
    const val PROP_ROOMS_SCREEN = "Rooms Tab Screen"
    const val SUBSCRIBERS_SCREEN = "subscribers_screen"
    const val PROP_SUBSCRIBERS_SCREEN = "Subscriber Screen"

    const val STREAM_ANNOUNCEMENT = "stream_announcement"

    const val GAME = "game"
    const val MOOD = "mood"
    const val LANGUAGE = "language"
    const val TEAM_OPTIONS = "team_options"

    const val EXISTING_QUALITY = "existingQuality"
    const val RECOMMENDED_QUALITY = "recommendedQuality"
    const val NEW_QUALITY = "newQuality"

    const val initiatedFrom = "initiatedFrom"
    const val bubble = "bubble"
    const val notification = "notification"
    const val PRIMARY_CLUB = "primary_club"
    const val PRIMARY_CLUB_NAME = "primary_club_name"
    const val PRIMARY_CLUB_THUMBNAIL = "primary_club_thumbnail"



    const val TRACK_START_STREAM_SETUP = "Start Stream Setup"
    const val TRACK_SELECT_GAME = "Select Game"
    const val TRACK_LANGUAGE = "Select Language"
    const val TRACK_MOOD = "Select Mood"
    const val TRACK_OPEN_MORE_GAMES = "Open More-games"
    const val TRACK_SELECT_GAME_MORE_GAMES = "Select Game (More-games)"
    const val TRACK_CLOSE_MORE_GAMES = "Close More-games"
    const val TRACK_SELECT_PLAYING_WITH = "Select Playing-with"
    const val TRACK_CLICK_BACK = "Click Back "
    const val TRACK_CLICK_NEXT = "Click Next "
    const val TRACK_CLICK_CONTINUE_ANYWAY = "Click Continue-anyway"
    const val TRACK_GAME_SELECTION = "(Game Selection)"
    const val TRACK_STREAM_DESCRIPTION = "(Stream Description)"
    const val TRACK_INSTALL_GAME = "Click Install-game"
    const val TRACK_EDIT_STREAM_TITLE = "Edit Stream Title"
    const val TRACK_EDIT_STREAM_DESCRIPTION = "Edit Stream Description"
    const val TRACK_STREAM_QUALITY_BOTTOMSHEET = "Open Stream Quality Bottomsheet"
    const val TRACK_SELECT_STREAM_QUALITY = "Select Stream Quality"
    const val TRACK_CLOSE_STREAM_QUALITY_BOTTOMSHEET = "Close Stream Quality Bottomsheet"
    const val TRACK_MIC_ON = "Mic On "
    const val TRACK_MIC_OFF = "Mic Off "
    const val TRACK_CAMERA_OFF = "Camera Off "
    const val TRACK_CAMERA_ON = "Camera On "
    const val TRACK_STREAM_PREVIEW = "(Stream Preview)"
    const val TRACK_CLICK_INFOBAR_BUTTON = "Click Infobar Button"
    const val TRACK_SELECT_INFOBAR = "Select Infobar"
    const val TRACK_Fill_INFOBAR = "Fill Infobar"
    const val TRACK_INFOBAR = "(Fill Infobar)"
    const val TRACK_SAVE = "Save "
    const val TRACK_REMOVE = "REMOVE "
    const val TRACK_CLOSE = "Close "
    const val TRACK_CLICK_START = "Click Start Stream"
    const val TRACK_CLICK_STOP = "Click Stop Stream"
    const val TRACK_START_STREAM = "Stream Start"
    const val TRACK_END_STREAM = "Stream End"
    const val TRACK_OPEN_STREAM_OVERLAY = "Open Stream Overlay"
    const val TRACK_CLOSE_STREAM_OVERLAY = "Close Stream Overlay"
    const val TRACK_STREAM_CAMERA_OFF = "Stream Camera Off"
    const val TRACK_STREAM_CAMERA_ON = "Stream Camera On"
    const val TRACK_STREAM_SCREENSHARE_OFF = "Stream ScreenShare Off"
    const val TRACK_STREAM_SCREENSHARE_ON = "Stream ScreenShare On"
    const val TRACK_STREAM_MIC_OFF = "Stream Mic Off"
    const val TRACK_STREAM_MIC_ON = "Stream Mic On"
    const val TRACK_CLICK_CHATS_TILE = "Click Chats Tile"
    const val TRACK_CLICK_DONATION_TILE = "Click Donation Tile"
    const val TRACK_CLICK_SUBSCRIBERS_TILE = "Click Subscriber Tile"
    const val TRACK_CLICK_EFFECTS_TILE = "Click Effects Tile"
    const val TOGGLE_PRIVATE_STREAM = "Toggle Private Stream"
    const val PROP_PRIVATE_STREAM = "privateStream"
    const val TRACK_CLICK_ADD_ACCOUNT = "Click Add Account"
    const val SIGN_UP = "Sign up"
    const val LOGIN = "Login"
    const val PROP_PLATFORM = "platform"
    const val REMOVE_ACCOUNT = "Remove Account"
    const val ID = "id"
    const val EMAIL = "email"
    const val ZAPS = "zaps"
    const val NAME = "name"
    const val TOGGLE = "Toggle "
    const val FB = "Facebook "
    const val TWITCH = "Twitch "
    const val YT = "Youtube "
    const val RTMP = "Rtmp"
    const val TYPE = "email"
    const val OPEN_YOUTUBE_BOTTOMSHEET = "Open Youtube bottonsheet"
    const val SELECT_YOUTUBE_ACCOUNT = "Select Youtube account"
    const val CLOSE_YOUTUBE_BOTTOMSHEET = "Close Youtube bottomsheet"
    const val CLOSE_FACEBOOK_BOTTOMSHEET = "Close Facebook bottomsheet"
    const val OPEN_FACEBOOK_BOTTOMSHEET = "Open Facebook bottonsheet"
    const val SELECT_FACEBOOK_ACCOUNT = "Select Facebook account"
    const val OPEN_TWITCH_BOTTOMSHEET = "Open Twitch bottonsheet"
    const val SELECT_TWITCH_ACCOUNT = "Select Twitch account"
    const val CLOSE_TWITCH_BOTTOMSHEET = "Close Twitch bottomsheet"

    const val ACTION = "action"
    const val TITLE = "title"
    const val DESCRIPTION = "descs"
    const val MESSAGE_ID = "message_id"
    const val ANALYTICS = "analytics"
    const val DEEPLINK = "deeplink"
    const val LOGOUT = "Logout"
    const val INSALL_ATTRIBUTE = "Install Attributed"
    const val SOURCE = "source" // FB, Google
    const val MEDIUM = "Medium" // Ad's, Influencer Promotion
    const val CAMPAIGN = "campaign"
    const val DEEP_LINK = "deep_link"
    const val PROVIDER = "provider"
    const val UTM_CAMPAIGN = "utm_campaign" // FB, Google
    const val UTM_SOURCE = "utm_source" // FB, Google
    const val UTM_MEDIUM = "utm_medium" // Ad's, Influencer Promotion
    const val STREAM_PREVIEW_SETTINGS = "previewSettings"
    const val TRACK_DND_ENABLE = "DND Enable"
    const val DID_APP_ENABLE_DND = "did_app_enable_dnd"
    const val CUSTOM_BANNER_URI = "custom_banner_uri"
    const val IS_CUSTOM_BANNER_URI_GIF = "is_custom_banner_uri_gif"
//    const val ROOM_AGORA_UID = "agoraUid"

    const val KYC_STATUS = "kycStatus"
    const val KYC_DETAILS = "kycDetails"
    const val ROOM_PUSHER_CHANNELS = "roomPusherChannel"

    // increment this number everytime you want to show onboarding screen/screen's for a new feature.
    const val NEW_FEATURE_NUMBER = "NEW_FEATURE_NUMBER_3"
    const val NEW_USER = "new_user"
    const val FIREBASE_AUTH = "firebase_token"
    const val APP_HEADER_TEXT = "app_header_text"
    const val APP_ICON_URL = "app_icon_url"
    const val SESSION_COUNT = "session_count"
    const val CUSTOM_RTMP = "custom"
    const val RECONNECT_STREAM_COACHMARK = "reconnect_stream_coachmark"

    const val FA_START_STREAM = "START_STREAM"
    const val FA_END_STREAM = "END_STREAM"
    const val FA_STREAM_CONNECTED = "STREAM_CONNECTED"
    const val FA_STREAM_FAILED = "STREAM_FAILED"

    const val FA_SETUP_STREAM = "STREAM_SETUP"
    const val FA_STREAM_INFO = "STREAM_INFO"
    const val FA_STREAM_SETTINGS = "STREAM_SETTINGS"
    const val FA_STREAM_PREVIEW = "STREAM_PREVIEW"

    const val TRACK_STREAM_PAGE_VIEW = "streaming_page"


    object Analytics {
        const val FAQ: String = "faq"
        const val FAQ_HOME_SCREEN: String = "faq_home_screen"

        object Property {
            const val IS_STREAMING = "Is Streaming: "
            const val STREAM_ID = "Stream Id: "
            const val REASON = "Reason"
            const val RETRY_RESET = "Retry_reset"
            const val STREAM_RUNNING = "Stream Running"
            const val STREAM_CRASH_EXCEPTION = "Exception"
        }

        const val STREAM_EXCEPTION_CAUGHT = "stream exception caught"
        const val SHOW_STREAM_CRASH_RETRY_DIALOG = "show stream crash retry dialog"
        const val STREAM_CRASH_RECONNECT = "stream crash reconnect"
        const val STREAM_CRASH_RECONNECTING = "stream crash reconnecting"
        const val STREAM_CRASH_RECONNECTED = "stream crash reconnected"
        const val STREAM_CRASH_CANCEL = "stream crash cancel"
        const val STREAM_CONNECTED = "Stream Connected"
        const val STREAM_DISCONNECTED = "Stream Disconnected"
        const val STREAM_FAILED = "Stream Failed"
        const val STREAM_RETRY = "Stream Retry"

        const val MIC_RETRY_LIMITER_INITIATED = "MIC retry limiter initiated"
        const val MIC_RETRY_LIMITER_LIMIT_REACHED = "MIC retry limiter limit reached"

        const val AUDIO_INPUT_BUFFER_AVAILABLE_AGAIN = "Audio Input Buffer Available Again"
        const val AUDIO_INPUT_BUFFER_NOT_AVAILABLE = "Audio Input Buffer Not Available"
        const val AUDIO_INPUT_BUFFER_NOT_AVAILABLE_FLUSH = "Audio Input Buffer Not Available Flush"

        const val VIDEO_INPUT_BUFFER_AVAILABLE_AGAIN = "Video Input Buffer Available Again"
        const val VIDEO_INPUT_BUFFER_NOT_AVAILABLE = "Video Input Buffer Not Available"
        const val VIDEO_INPUT_BUFFER_NOT_AVAILABLE_FLUSH = "Video Input Buffer Not Available Flush"

        const val UNABLE_TO_INITIALIZE_INTERNAL_AUDIO = "Unable to initialize internal audio"
        const val MEDIA_CODEC_EXCEPTION = "media codec exception"
        const val CODEC_ILLEGAL_STATE_EXCEPTION = "illegal state codec exception"

        const val VIDEO_BITRATE = "Video bitrate: "
        const val VIDEO_ENCODER_RESET = "Video encoder reset"
        const val AUDIO_ENCODER_START = "Audio encoder start"

        const val END_STREAM_DIALOG = "End Stream Dialog Shown"
        const val END_STREAM_API_CALL = "End Stream Api Called"

        const val STREAM_RETRY_DIALOG_TO_BE_SHOWN = "Stream retry pop-up to be shown"
        const val STREAM_RETRY_DIALOG_SHOWN = "Stream retry pop-up shown"
        const val STREAM_RETRY_DIALOG_RECONNECT = "Stream Retry dialog reconnect"
        const val STREAM_RETRY_DIALOG_STOP = "Stream Retry dialog stop"

        const val STREAM_SERVICE_CREATED = "Stream Service Created"
        const val STREAM_SERVICE_DESTROYED = "Stream Service Destroyed"

        const val STREAM_NOTIFICATION_CHANGE_ENDING = "Stream Notification Change Ending"
        const val STREAM_NOTIFICATION_CHANGE_CANCELING = "Stream Notification Change Canceling"
        const val STREAM_NOTIFICATION_CHANGE_LIVE = "Stream Notification Change Live"

        const val STREAM_MANAGER_STOPPING = "Stream Manager Stopping"

        const val LOW_MEMORY = "Low Memory"

        const val REMOVING_BUBBLE = "Removing bubble"
        const val SHOWING_BUBBLE = "Showing bubble"
        const val BUBBLE_NOT_VISIBLE = "Bubble not visible"
        const val OPEN_ANNOUNCEMENT = "Opened Announcement BottomSheet Stream"
        const val STREAM_NOW_OPEN_ANNOUNCEMENT = "stream now open announcement"
        const val REPLY_TO_CHAT = "Reply-to-chat"
        const val DRAW_ANNOUNCEMENT = "Created Announcement View for Stream"

        const val DONATION_EFFECT_START = "Donation effect start"
        const val DONATION_EFFECT_COMPLETE = "Donation effect complete"
        const val DONATION_EFFECT_END = "Donation effect end"

        const val FORCE_RECONNECT_PUSHER_EVENT = "Force reconnect pusher event received"
        const val STREAM_FORCE_RECONNECT = "Stream force reconnect"

        const val DEFAULT_OVERLAY_ATTACHED = "Default overlay attached"
        const val CUSTOM_OVERLAY_ATTACHED = "Custom overlay attached"
        const val OVERLAY_NOT_PRESENT = "Overlay not present"
        const val ATTACH_CLIENT_OVERLAY = "Attach client overlay"

        const val START_SCREEN_RECORDER = "start_recording"
        const val END_SCREEN_RECORDER = "end_recording"

    }

    object Links {
        const val DISCORD = "https://discord.gg/N4s8uNPEPN"
    }

    val context = Dispatchers.IO + CoroutineExceptionHandler { _, t ->
        t.printStackTrace()
    }


}

object Coachmark {

    const val COACHMARK_1_AUDIO_ISSUES = "coachmark_1_audio_issues"

    fun shouldShowCoachmark(coachMarkName: String): Boolean {
        val isUserLoggedIn = AuthUtils.isUserTokenPresent()
        val isFirstSession = Prefs.getInt(Constants.SESSION_COUNT, 0) < 1
        val correctAndroidVersion =
            Build.VERSION.SDK_INT == Build.VERSION_CODES.P || Build.VERSION.SDK_INT == 30

        val toShow = Prefs.getBoolean(coachMarkName, false).not()
                && isUserLoggedIn && isFirstSession.not() && correctAndroidVersion
        if (toShow)
            Prefs.putBoolean(coachMarkName, true)
        return toShow
    }

}