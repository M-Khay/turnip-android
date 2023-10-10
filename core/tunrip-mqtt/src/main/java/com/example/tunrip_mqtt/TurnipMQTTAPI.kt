package com.example.tunrip_mqtt

import android.content.Context
import com.example.tunrip_mqtt.data.ChatData
import com.example.tunrip_mqtt.data.HeartBeatData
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
    fun publishZapSeenEvent(zapId : String, zapTimestamp: Long, feed : String, swipeFromZapId : String, chainId : String)

    fun subscribeForNewZaps(
        profileId: String,
        callback: MqttCallback
    )

    fun unSubscribeForNewZaps(
        profileId: String
    )

}