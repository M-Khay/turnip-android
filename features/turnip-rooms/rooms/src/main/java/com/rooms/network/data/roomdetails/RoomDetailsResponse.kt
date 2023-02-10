package com.rooms.network.data.roomdetails

import android.util.Log
import androidx.annotation.Keep
import com.rooms.appState.cache
import gg.turnip.streamer.network.processor.ResponseProcessor

@Keep
data class RoomDetailsResponse(val data : RoomInfo)

class RoomDetailResponseProcessor: ResponseProcessor<RoomDetailsResponse> {
    companion object {
        val TAG: String = RoomDetailResponseProcessor::class.java.name
    }
    override fun process(data: RoomDetailsResponse) {
        Log.d(TAG,"cache the room detail response: $data")
        data.data.cache()
    }
}

