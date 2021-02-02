package gg.turnip.api

import android.app.Activity
import android.content.Intent
import androidx.lifecycle.MutableLiveData
import java.nio.ByteBuffer
import java.util.*

interface StreamerApi {
    fun launch(activity: Activity)
    fun isStreamRunning() : Boolean
    fun isStreamerFlow(intent: Intent) : Boolean
    fun onRawAudioSourceReceived(data: MutableLiveData<ByteArray?>)
    fun getRawAudioSource() : MutableLiveData<ByteArray?>?
    fun onProvideByteBuffer(buffer : Queue<ByteArray>)
    fun getRawAudioBuffer() : Queue<ByteArray>?
}