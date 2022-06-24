package gg.turnip.streamer.impl

import android.app.Activity
import android.content.Intent
import gg.turnip.api.StreamerApi
import gg.turnip.streamer.StreamerActivity
import gg.turnip.streamer.appState.UserStateManager
import gg.turnip.streamer.utils.Constants.IS_STREAM_END

class StreamerApiImpl : StreamerApi {
    override fun launch(activity: Activity) {
        StreamerActivity.launch(activity)
    }

    override fun isStreamRunning(): Boolean {
        //TODO: Read from sharedPreference
        return false
    }

    override fun isStreamerFlow(intent: Intent): Boolean {
        return intent.hasExtra(IS_STREAM_END)
    }

    override fun onLoginStateChanged() {
        UserStateManager.onLoginStateChanged()
    }
}