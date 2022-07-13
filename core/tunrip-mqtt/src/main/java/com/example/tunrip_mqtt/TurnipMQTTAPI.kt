package com.example.tunrip_mqtt

import android.content.Context
import org.eclipse.paho.client.mqttv3.MqttCallback

interface TurnipMqttAPI {

    fun subscribeForRoomReacts(
        context: Context,
        userName: String,
        token: String,
        roomId: String,
        clubId: String,
        callback: MqttCallback
    )

    fun unSubscribeForAudioRoomReactions(
        roomId: String,
        clubId:String,
    )

    fun publishReaction(clubId: String, roomId: String,reaction : String, userId: String)

}