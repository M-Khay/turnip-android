package gg.turnip.streamer.ui.streamSetup.bottomSheet.streamDelay

import androidx.annotation.Keep

@Keep
data class StreamDelayModel(
    val delayTitle : String,
    val delaySubTitle: String,
    val delaySubtitleIcon: Int,
    val delayValueInSec: Int
)