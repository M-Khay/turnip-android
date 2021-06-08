package com.example.turnip_audio

import androidx.lifecycle.MutableLiveData
import com.example.turnip_audio.data.SpeakerData
import java.util.*

interface TurnipAudioApi {

    fun addAudioSourceBuffer(buffer: Queue<ByteArray>)
    fun registerAudioSourceListener(listener : AudioSourceListener)
    fun removeAudioSource()
    fun removeAudioSourceListener(listener: AudioSourceListener)
    fun addSpeakerLiveData(liveData: MutableLiveData<SpeakerData>)
    fun removeSpeakerLiveData()
    fun getSpeakerLiveData() : MutableLiveData<SpeakerData>?
}

interface AudioSourceListener {
    fun onAudioBufferAdded(buffer: Queue<ByteArray>)
    fun onAudioBufferRemoved()
}
