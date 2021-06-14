package gg.turnip.streamer.network.data.kyc

import androidx.annotation.Keep

@Keep
data class EarningsResponse(val data : EarningDetails)

@Keep
data class EarningDetails(val settled : EarningsBreakup, val pending : EarningsBreakup, val total : EarningsBreakup)

@Keep
data class EarningsBreakup(val roomEntry : Double, val donation : Double, val total: Double)