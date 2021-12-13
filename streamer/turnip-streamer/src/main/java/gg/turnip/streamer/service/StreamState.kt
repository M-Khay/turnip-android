package gg.turnip.streamer.service

sealed class StreamState {
    object Ready: StreamState()
    object Connecting: StreamState()
    object Live: StreamState()
    object Reconnecting: StreamState()
    object End: StreamState()
    object Cancel: StreamState()
}

fun StreamState.isStreaming(): Boolean = when (this) {
    StreamState.Live, StreamState.Reconnecting -> true
    else -> false
}