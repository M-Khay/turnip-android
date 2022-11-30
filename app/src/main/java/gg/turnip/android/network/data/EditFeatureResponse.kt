package gg.turnip.android.network.data

import androidx.annotation.Keep
import gg.turnip.streamer.ui.streamSetup.gameSelect.FeatureFlags

@Keep
data class EditFeatureResponse(val data: EditFeatureResponseDetails)

@Keep
data class EditFeatureResponseDetails(val featureFlags: FeatureFlags?)

