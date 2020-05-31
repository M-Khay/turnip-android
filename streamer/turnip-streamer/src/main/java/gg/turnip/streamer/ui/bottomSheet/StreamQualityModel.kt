package gg.turnip.streamer.ui.bottomSheet

data class StreamQualityModel(
    var quality: String,
    var network_req: String,
    var recommended: Boolean,
    var select: Boolean
)