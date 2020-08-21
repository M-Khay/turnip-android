package gg.turnip.streamer.utils

import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers

object Constants {

    const val TOOLTIP_TEXT = "tooltip_text"


    const val ACCESS_TOKEN = "access_token"
    const val FB_AUTH_TOKEN = "fb_auth_token"
    const val YOUTUBE_AUTH_TOKEN = "youtube_auth_token"
    const val IS_FIRST_TIME_USER = "isFirstTimeUser"
    const val SHOULD_OPEN_INFOBAR_SETTINGS = "shouldOpenInfoBarSetting"

    const val YT_LOGIN_API =
        "https://accounts.google.com/o/oauth2/v2/auth?access_type=offline&scope=https%3A%2F%2Fwww.googleapis.com%2Fauth%2Fyoutube%20https%3A%2F%2Fwww.googleapis.com%2Fauth%2Fuserinfo.email%20https%3A%2F%2Fwww.googleapis.com%2Fauth%2Fuserinfo.profile&response_type=code&client_id=980128397010-p88ejh3u65bv4qs7gcqelp04024ve1p9.apps.googleusercontent.com&redirect_uri=https%3A%2F%2Fasphalt.turnip.gg%2Fapi%2Fv1%2Foauth%2Fredirect%2Fgoogle&prompt=consent"
    const val TURNIP_CONTACT_EMAIL = "hello@turnip.gg"
    const val TURNIP_PRIVACY_URL = "https://turnip.gg/privacy/"
    const val TURNIP_TERMS_AND_CONDITIONS_URL = "https://turnip.gg/terms/"

    const val IS_STREAM_END = "isStreamEnd"


    const val STREAM_SETUP = "stream_setup"
    const val HOME = "home"
    const val HOME_SCREEN = "streamer_home"
    const val PROP_HOME_SCREEN = "Streamer Home"
    const val GAME_SELECTION = "game_selection"
    const val PROP_GAME_SELECTION = "Game Selection"
    const val STREAM_DESCRIPTION = "stream_description"
    const val PROP_STREAM_DESCRIPTION = "Stream Description"
    const val STREAM_SETTINGS = "stream_settings"
    const val PROP_STREAM_SETTINGS = "Stream Settings"
    const val STREAM_PREVIEW = "stream_preview"
    const val PROP_STREAM_PREVIEW = "Stream Preview"
    const val STREAMING = "streaming"
    const val PROP_STREAMING = "Stream"
    const val START_STREAMING = "pre_streaming"
    const val END_STREAMING = "end_stream "
    const val PROP_END_STREAMING = "end_stream "
    const val PROP_START_STREAMING = "Pre Stream (Bubble)"
    const val DURING_STREAM = "streaming"
    const val PROFILE = "profile"
    const val PROP_PROFILE = "Profile"
    const val CHAT_SCREEN = "chats_screen"
    const val PROP_CHAT_SCREEN = "Chats Screen"

    const val DONATIONS_SCREEN = "chats_screen"
    const val PROP_DONATIONS_SCREEN = "Chats Screen"
    const val EFFECTS_SCREEN = "effects_screen"
    const val PROP_EFFECTS_SCREEN = "Effects Screen"
    const val SUBSCRIBERS_SCREEN = "subscribers_screen"
    const val PROP_SUBSCRIBERS_SCREEN = "Subscriber Screen"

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
    const val TRACK_SAVE = "SAVE "
    const val TRACK_REMOVE = "REMOVE "
    const val TRACK_CLICK_START = "Click Start Stream"
    const val TRACK_CLICK_STOP = "Click Stop Stream"
    const val TRACK_START_STREAM = "Stream Start"
    const val TRACK_END_STREAM = "Stream End"
    const val TRACK_OPEN_STREAM_OVERLAY = "Open Stream Overlay"
    const val TRACK_CLOSE_STREAM_OVERLAY = "Close Stream Overlay"
    const val TRACK_STREAM_CAMERA_OFF = "Stream Camera Off"
    const val TRACK_STREAM_CAMERA_ON = "Stream Camera On"
    const val TRACK_STREAM_MIC_OFF = "Stream Mic Off"
    const val TRACK_STREAM_MIC_ON = "Stream Mic On"
    const val TRACK_CLICK_CHATS_TILE = "Click Chats Tile"
    const val TRACK_CLICK_DONATION_TILE = "Click Donation Tile"
    const val TRACK_CLICK_SUBSCRIBERS_TILE = "Click Subscriber Tile"
    const val TRACK_CLICK_EFFECTS_TILE = "Click Effects Tile"


    val context = Dispatchers.IO + CoroutineExceptionHandler { _, t ->
        t.printStackTrace()
    }

}