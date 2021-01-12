package gg.turnip.streamer.impl

import android.app.Activity
import android.content.Intent
import androidx.lifecycle.MutableLiveData
import gg.turnip.api.StreamerApi
import gg.turnip.streamer.StreamerActivity
import gg.turnip.streamer.utils.Constants.IS_STREAM_END

class StreamerApiImpl : StreamerApi {

    private var externalAudioSource : MutableLiveData<ByteArray?>? = null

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

    override fun onRawAudioSourceReceived(data: MutableLiveData<ByteArray?>) {
        externalAudioSource = data
    }

    override fun getRawAudioSource() = externalAudioSource
}