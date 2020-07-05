package gg.turnip.streamer.utils

import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers

object Constants {

    const val TOOLTIP_TEXT = "tooltip_text"

    //endpoints
    const val ACCESS_TOKEN = "access_token"
    const val FB_AUTH_TOKEN = "fb_auth_token"
    const val YOUTUBE_AUTH_TOKEN = "youtube_auth_token"
    const val IS_FIRST_TIME_USER = "isFirstTimeUser"
    const val SHOULD_OPEN_INFOBAR_SETTINGS = "shouldOpenInfoBarSetting"

    val context = Dispatchers.IO + CoroutineExceptionHandler { _, t ->
        t.printStackTrace()
    }

}