package com.rooms.network.data.zap.data

import androidx.annotation.Keep
import org.json.JSONObject

@Keep
data class ChainHeader(
    var text: String?,
    var iconUrl: String?,
    var undoText: String?,
    var metaData: JSONObject?,
    var dismissible: Boolean?
)