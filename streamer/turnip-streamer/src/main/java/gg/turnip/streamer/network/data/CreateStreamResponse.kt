package gg.turnip.streamer.network.data

data class CreateStreamResponse(val data: Data)
data class Data(val rtmp: Rtmp, val _id: String, val channelId: String, val clientStream: Boolean?, val clientOverlay: Boolean?, val watchPartyRoomId : String?)
data class Rtmp(val streamkey: String, val url: String)