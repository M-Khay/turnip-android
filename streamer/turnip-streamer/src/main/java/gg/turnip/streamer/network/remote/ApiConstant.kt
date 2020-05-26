package gg.turnip.streamer.network.remote

import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers


object ApiConstant {

    //endpoints
    const val GAME_LIST = "test"
    const val STREAM_OPTIONS = "api/v1/streams/options"

    val context = Dispatchers.IO + CoroutineExceptionHandler { _, t ->
        t.printStackTrace()
    }

}