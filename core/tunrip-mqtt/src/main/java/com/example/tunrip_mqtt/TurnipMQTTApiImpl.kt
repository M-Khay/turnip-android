package com.example.tunrip_mqtt

import android.content.Context
import com.example.tunrip_mqtt.data.ChatData
import com.example.tunrip_mqtt.data.HeartBeatData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.eclipse.paho.client.mqttv3.MqttCallback

class TurnipMQTTApiImpl : TurnipMqttAPI {

    override fun subscribeForRoomReacts(
        context: Context,
        userName: String,
        token: String,
        roomId: String,
        clubId: String,
        callback: MqttCallback
    ) {
        MQTTManager.subscribeForAudioRoomReactions(context,userName,token,roomId, clubId, callback)
    }

    override fun unSubscribeForAudioRoomReactions(roomId: String, clubId: String) {
        MQTTManager.unSubscribeForAudioRoomReactions(roomId, clubId)
    }

    override fun publishReaction(clubId: String, roomId: String,reaction : String, userId: String) {
        MQTTManager.publishReaction(clubId, roomId, reaction, userId)
    }

    override fun publishSentMessage(clubId: String, roomId: String,data: ChatData) {
        MQTTManager.publishSentMessage(clubId, roomId, data)
    }

    override fun emitHeartBeat(
        context: Context,
        userName: String,
        token: String,
        data: HeartBeatData
    ) {
        MQTTManager.emitHeartBeat(context = context,
            userName = userName,
            token = token,
            data)
    }

    override fun subscribeForRoomMetaData(
        context: Context,
        userName: String,
        token: String,
        roomId: String,
        callback: MqttCallback
    ) {
        MQTTManager.subscribeForRoomMetaData(context, userName, token, roomId, callback)
    }

    override fun unSubscribeForRoomMetaData(roomId: String) {
        MQTTManager.unSubscribeForRoomMetaData(roomId)
    }
}