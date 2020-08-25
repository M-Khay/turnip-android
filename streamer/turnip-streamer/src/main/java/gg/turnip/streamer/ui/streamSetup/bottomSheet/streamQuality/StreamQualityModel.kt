package gg.turnip.streamer.ui.streamSetup.bottomSheet.streamQuality

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class StreamQualityModel(
    var quality: String,
    var network_req: String,
    var recommended: Boolean,
    var enabled: Boolean,
    var select: Boolean,
    var value: Int,
    var speed: Int
) : Parcelable