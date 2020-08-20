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

    const val YT_LOGIN_API = "https://accounts.google.com/o/oauth2/v2/auth?access_type=offline&scope=https%3A%2F%2Fwww.googleapis.com%2Fauth%2Fyoutube%20https%3A%2F%2Fwww.googleapis.com%2Fauth%2Fuserinfo.email%20https%3A%2F%2Fwww.googleapis.com%2Fauth%2Fuserinfo.profile&response_type=code&client_id=980128397010-p88ejh3u65bv4qs7gcqelp04024ve1p9.apps.googleusercontent.com&redirect_uri=https%3A%2F%2Fasphalt.turnip.gg%2Fapi%2Fv1%2Foauth%2Fredirect%2Fgoogle&prompt=consent"
    const val  TURNIP_CONTACT_EMAIL = "hello@turnip.gg"
    const val  TURNIP_PRIVACY_URL = "https://turnip.gg/privacy/"
    const val  TURNIP_TERMS_AND_CONDITIONS_URL = "https://turnip.gg/terms/"

    const val  IS_STREAM_END = "isStreamEnd"


    const val  STREAM_SETUP = "streamSetup"
    const val  HOME = "home"
    const val  HOME_SCREEN = "streamerHome"
    const val  GAME_SELECTION = "gameSelection"
    const val  STREAM_DESCRIPTION = "streamDescription"
    const val  STREAM_SETTINGS = "streamSettings"
    const val  STREAM_PREVIEW = "streamPreview"
    const val  START_STREAMING = "preStreaming"
    const val  DURING_STREAM = "streaming"
    const val  PROFILE = "profile"

    const val  GAME = "game"
    const val  MOOD = "mood"
    const val  LANGUAGE = "language"



    const val  TRACK_START_STREAM_SETUP = "startStreamSetup"
    const val  TRACK_SELECT_GAME = "selectGame"
    const val  TRACK_LANGUAGE = "selectLanguage"
    const val  TRACK_MOOD = "selectMood"



    val context = Dispatchers.IO + CoroutineExceptionHandler { _, t ->
        t.printStackTrace()
    }

}