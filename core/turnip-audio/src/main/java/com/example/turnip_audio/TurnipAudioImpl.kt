package com.example.turnip_audio

import androidx.lifecycle.MutableLiveData
import com.example.turnip_audio.data.SpeakerData
import java.util.*

class TurnipAudioImpl : TurnipAudioApi {

    private var mExternalAudioBuffer: Queue<ByteArray>? = null
    private var listeners: MutableList<AudioSourceListener> = mutableListOf()
    private var speakerData : MutableLiveData<SpeakerData>? = null

    override fun addAudioSourceBuffer(buffer: Queue<ByteArray>) {
        mExternalAudioBuffer = buffer
        notifyListeners()
    }

    private fun notifyListeners() {
        listeners.forEach { listener ->
            if (mExternalAudioBuffer == null) {
                listener.onAudioBufferRemoved()
            } else {
                listener.onAudioBufferAdded(mExternalAudioBuffer!!)
            }
        }
    }

    override fun registerAudioSourceListener(listener: AudioSourceListener) {
        listeners.add(listener)
        notifyListeners()
    }

    override fun removeAudioSource() {
        mExternalAudioBuffer = null
        notifyListeners()
    }

    override fun removeAudioSourceListener(listener: AudioSourceListener) {
        listeners.forEachIndexed { index, sourceListener ->
            if (sourceListener == listener) {
                listeners.removeAt(index)
            }
        }
    }

    override fun addSpeakerLiveData(liveData: MutableLiveData<SpeakerData>) {
        speakerData = liveData
    }

    override fun removeSpeakerLiveData() {
        speakerData?.postValue(null)
        speakerData = null
    }

    override fun getSpeakerLiveData() = speakerData

}