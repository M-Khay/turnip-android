package gg.turnip.streamer.impl

import android.app.Activity
import gg.turnip.api.StreamerApi
import gg.turnip.streamer.StreamerActivity

class StreamerApiImpl : StreamerApi {
    override fun launch(activity: Activity) {
        StreamerActivity.launch(activity)
    }

    override fun isStreamRunning(): Boolean {
        //TODO: Read from sharedPreference
        return false
    }
}