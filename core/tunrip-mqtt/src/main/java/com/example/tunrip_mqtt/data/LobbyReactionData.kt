package com.example.tunrip_mqtt.data

import androidx.annotation.Keep
import com.example.tunrip_mqtt.VERSION

@Keep
data class LobbyReactionData(val userId : String, val pic : String = "",val reaction : String,
                             val clientTimestamp : Long= System.currentTimeMillis(),
                             val v : String= VERSION)

@Keep
data class ReactionsDataReceived(val type : String,val userId : String,val clientTimestamp :Long,
                                 val serverTimestamp : String,val v : String, val payload : ReactionData)

@Keep
data class ReactionData(val reaction : String)