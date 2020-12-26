package gg.turnip.streamer.ui.streamSetup.bottomSheet.streamerError

import gg.turnip.streamer.network.remote.ErrorCTA

data class ErrorParam(
    val title: String,
    val desc: String,
    val actionText: String,
    val ctas : Array<ErrorCTA>?
)