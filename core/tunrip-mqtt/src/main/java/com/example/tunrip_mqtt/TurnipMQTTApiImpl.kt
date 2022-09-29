package com.example.tunrip_mqtt

import android.content.Context
import com.example.tunrip_mqtt.data.ChatData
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
}