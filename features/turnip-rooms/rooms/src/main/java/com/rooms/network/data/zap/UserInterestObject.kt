package com.rooms.network.data.zap

import androidx.annotation.Keep
import gg.turnip.auth.network.data.UserInterestObject

@Keep
data class AllTopicsList(val topics:List<UserInterestObject>)

