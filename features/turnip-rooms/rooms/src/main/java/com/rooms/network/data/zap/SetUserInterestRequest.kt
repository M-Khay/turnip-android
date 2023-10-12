package com.rooms.network.data.zap

import androidx.annotation.Keep

@Keep
data class SetUserInterestRequest(val topics:List<String>)
