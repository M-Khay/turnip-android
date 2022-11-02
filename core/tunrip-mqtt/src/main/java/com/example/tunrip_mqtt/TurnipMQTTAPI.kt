package com.example.tunrip_mqtt

import android.content.Context
import com.example.tunrip_mqtt.data.ChatData
import com.example.tunrip_mqtt.data.HeartBeatData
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

    fun publishSentMessage(clubId: String, roomId: String,data: ChatData)

    fun emitHeartBeat(context: Context,
                      userName: String,
                      token: String,
                      data: HeartBeatData)


    fun subscribeForRoomMetaData(context: Context,
                                 userName: String,
                                 token: String,
                                 roomId: String,
                                 callback: MqttCallback)

    fun unSubscribeForRoomMetaData(
        roomId: String,
    )
}