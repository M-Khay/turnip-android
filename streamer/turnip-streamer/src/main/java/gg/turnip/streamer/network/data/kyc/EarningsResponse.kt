package gg.turnip.streamer.network.data.kyc

import androidx.annotation.Keep

@Keep
data class EarningsResponse(val data : EarningDetails)

@Keep
data class EarningDetails(val settledAmount : Double, val pendingAmount : Double, val totalAmount : Double)