package gg.turnip.streamer.network.data.kyc

import androidx.annotation.Keep

@Keep
data class EarningsResponse(val data: EarningDetails)


//@Keep
//data class EarningDetails(
//    val settledAmount: Double,
//    val pendingAmount: Double,
//    val totalAmount: Double
//)


@Keep
data class EarningDetails(
    val pending: PendingAmount,
    val settled: SettledAmount,
    val total: TotalAmount
)

data class PendingAmount(val roomEntry: Double, val donation: Double, val total: Double)
data class SettledAmount(val roomEntry: Double, val donation: Double, val total: Double)
data class TotalAmount(val roomEntry: Double, val donation: Double, val total: Double)
