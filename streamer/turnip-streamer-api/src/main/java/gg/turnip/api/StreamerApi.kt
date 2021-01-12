package gg.turnip.api

import android.app.Activity
import android.content.Intent
import androidx.lifecycle.MutableLiveData

interface StreamerApi {
    fun launch(activity: Activity)
    fun isStreamRunning() : Boolean
    fun isStreamerFlow(intent: Intent) : Boolean
    fun onRawAudioSourceReceived(data: MutableLiveData<ByteArray?>)
    fun getRawAudioSource() : MutableLiveData<ByteArray?>?
}