package gg.turnip.streamer.network.remote

import androidx.annotation.Keep
import org.json.JSONObject

@Keep
data class ErrorResponse(
    val errors: List<Error>
)

@Keep
data class Error(
    val detail: String,
    val title: String,
    val ctas : Array<ErrorCTA>
)

@Keep
data class ErrorCTA(val text : String, val link : String) {
    override fun toString(): String {
        val json = JSONObject()
        json.put("text" , text)
        json.put("link", link)
        return json.toString()
    }
}