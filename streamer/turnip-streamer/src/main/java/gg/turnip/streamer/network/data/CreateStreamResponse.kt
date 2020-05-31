package gg.turnip.streamer.network.data

data class CreateStreamResponse(val rtmp: Rtmp)
data class Rtmp(val streamKey: String, val url: String)