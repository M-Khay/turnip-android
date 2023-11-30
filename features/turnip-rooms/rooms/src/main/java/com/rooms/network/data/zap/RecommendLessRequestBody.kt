package com.rooms.network.data.zap

import androidx.annotation.Keep

@Keep
data class RecommendLessRequestBody(val data : RecommendLessRequest)

@Keep
data class RecommendLessRequest(val chainId : String, val metaData : Any? = null)