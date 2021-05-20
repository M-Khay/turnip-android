package com.example.turnip_audio

import java.util.*

interface TurnipAudioApi {

    fun addAudioSourceBuffer(buffer: Queue<ByteArray>)
    fun registerAudioSourceListener(listener : AudioSourceListener)
    fun removeAudioSource()
    fun removeAudioSourceListener(listener: AudioSourceListener)
}

interface AudioSourceListener {
    fun onAudioBufferAdded(buffer: Queue<ByteArray>)
    fun onAudioBufferRemoved()
}
