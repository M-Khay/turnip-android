package com.example.tunrip_mqtt

import android.content.Context
import com.example.tunrip_mqtt.data.ChatData
import com.example.tunrip_mqtt.data.HeartBeatData
import gg.turnip.auth.util.AuthPrefsUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.eclipse.paho.client.mqttv3.MqttCallback

class TurnipMQTTApiImpl(applicationContext: Context) : TurnipMqttAPI {

    val mqttManager = MQTTManager(applicationContext)

    override fun subscribeForRoomReacts(
        roomId: String,
        clubId: String,
        callback: MqttCallback
    ) {
        mqttManager.subscribeForAudioRoomReactions(roomId, clubId, callback)
    }

    override fun unSubscribeForAudioRoomReactions(roomId: String, clubId: String) {
        mqttManager.unSubscribeForAudioRoomReactions(roomId, clubId)
    }

    override fun publishReaction(clubId: String, roomId: String,reaction : String) {
        mqttManager.publishReaction(clubId, roomId, reaction)
    }

    override fun publishSentMessage(clubId: String, roomId: String,data: ChatData) {
        mqttManager.publishSentMessage(clubId, roomId, data)
    }

    override fun publishZapSeenEvent(
        zapId: String,
        zapTimestamp: Long,
        feed : String,
        swipeFromZapId : String,
        chainId : String
    ) {
        mqttManager.publishZapSeen(zapId,zapTimestamp,feed,swipeFromZapId, chainId)
    }

    override fun emitHeartBeat(
        context: Context,
        userName: String,
        token: String,
        data: HeartBeatData
    ) {
        mqttManager.emitHeartBeat(context = context,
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
        mqttManager.subscribeForRoomMetaData(context, userName, token, roomId, callback)
    }

    override fun unSubscribeForRoomMetaData(roomId: String) {
        mqttManager.unSubscribeForRoomMetaData(roomId)
    }

    override fun subscribeForNewZaps(profileId: String, callback: MqttCallback) {
        mqttManager.subscribeForNewZaps(profileId, callback)
    }

    override fun unSubscribeForNewZaps(profileId: String) {
        mqttManager.unSubscribeForNewZaps(profileId)
    }
}