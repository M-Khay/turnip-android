package com.example.tunrip_mqtt

import android.content.Context
import com.example.tunrip_mqtt.data.ChatData
import org.eclipse.paho.client.mqttv3.MqttCallback
import java.sql.Timestamp

interface TurnipMqttAPI {

    fun subscribeForRoomReacts(
        roomId: String,
        clubId: String,
        callback: MqttCallback
    )

    fun unSubscribeForAudioRoomReactions(
        roomId: String,
        clubId:String,
    )

    fun publishReaction(clubId: String,roomId: String,reaction : String)

    fun publishSentMessage(clubId: String, roomId: String,data: ChatData)

    fun publishZapSeenEvent(zapId : String, zapTimestamp: Long)

}