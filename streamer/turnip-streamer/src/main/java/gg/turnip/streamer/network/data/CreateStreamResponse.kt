package gg.turnip.streamer.network.data

data class CreateStreamResponse(val data: Data)
data class Data(val rtmp: Rtmp)
data class Rtmp(val streamKey: String, val url: String)