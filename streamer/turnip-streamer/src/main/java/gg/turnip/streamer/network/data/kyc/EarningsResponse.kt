package gg.turnip.streamer.network.data.kyc

import androidx.annotation.Keep

@Keep
data class EarningsResponse(val data: EarningDetails)


@Keep
data class EarningDetails(
    val pending: PendingAmount,
    val settled: SettledAmount,
    val total: TotalAmount
)

@Keep
data class PendingAmount(val roomEntry: Double, val donation: Double, val total: Double)
@Keep
data class SettledAmount(val roomEntry: Double, val donation: Double, val total: Double)
@Keep
data class TotalAmount(val roomEntry: Double, val donation: Double, val total: Double)
