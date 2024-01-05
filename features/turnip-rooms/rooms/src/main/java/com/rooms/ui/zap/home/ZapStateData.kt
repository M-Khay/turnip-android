package com.rooms.ui.zap.home

import androidx.annotation.Keep
import com.rooms.network.data.zap.BaseFeedObject
import com.rooms.network.data.zap.ZapDetails
import java.sql.Timestamp

@Keep
data class ZapStateData(val zap: BaseFeedObject,
                        val xPosition: Int,
                        val yPosition: Int,
                        val chainLength: Int,
                        val timestamp: Long = System.currentTimeMillis(),
                        val swipeFromZapId: String,
                        val chainId: String,
                        val maxScroll : Int?)