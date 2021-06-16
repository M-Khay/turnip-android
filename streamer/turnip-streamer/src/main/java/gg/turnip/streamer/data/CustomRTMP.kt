package gg.turnip.streamer.data

import com.google.gson.Gson

data class CustomRTMP(val url : String, val key : String) {

    fun toJsonString() : String {
        return Gson().toJson(this@CustomRTMP)
    }
}
