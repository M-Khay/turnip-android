package com.example.turnip_audio

import androidx.lifecycle.MutableLiveData
import java.util.*

interface TurnipAudioApi {

    fun addAudioSourceBuffer(buffer: Queue<ByteArray>)
    fun registerAudioSourceListener(listener : AudioSourceListener)
    fun removeAudioSource()
    fun removeAudioSourceListener(listener: AudioSourceListener)
    fun addSpeakerLiveData(liveData: MutableLiveData<Pair<String,String>>)
    fun removeSpeakerLiveData()
    fun getSpeakerLiveData() : MutableLiveData<Pair<String,String>>?
}

interface AudioSourceListener {
    fun onAudioBufferAdded(buffer: Queue<ByteArray>)
    fun onAudioBufferRemoved()
}
