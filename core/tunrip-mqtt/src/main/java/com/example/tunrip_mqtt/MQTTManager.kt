package com.example.tunrip_mqtt

import android.content.Context
import android.util.Log
import com.example.tunrip_mqtt.data.ChatData
import com.example.tunrip_mqtt.data.LobbyReactionData
import com.example.tunrip_mqtt.data.ZapInfo
import com.example.tunrip_mqtt.data.ZapSeenMetadata
import com.google.gson.Gson
import gg.turnip.auth.util.AuthPrefsUtil
import org.eclipse.paho.client.mqttv3.IMqttActionListener
import org.eclipse.paho.client.mqttv3.IMqttToken
import org.eclipse.paho.client.mqttv3.MqttCallback

const val VERSION = "0.1"
const val PLATFORM = "Android"

class MQTTManager(val context: Context) {

    var mqttClient: MQTTClient? = null

    private fun getClient(): MQTTClient {
        if (mqttClient == null) {
            mqttClient = MQTTClient()
        }
        return mqttClient!!
    }

    fun subscribeForAudioRoomReactions(
        roomId: String,
        clubId: String,
        callback: MqttCallback
    ) {
        val topic = "/comm/$clubId/$roomId/lobby_reaction"
        getClient().subscribe(topic,callback, context)
    }

    fun unSubscribeForAudioRoomReactions(
        roomId: String,
        clubId: String,
    ) {

        val topic = "/comm/$clubId/$roomId/lobby_reaction"
        mqttClient?.unsubscribe(topic, object : IMqttActionListener {
            override fun onSuccess(asyncActionToken: IMqttToken?) {
                Log.d(TAG, "onSuccess: $topic")
            }

            override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                Log.d(TAG, "onFailure: ")
            }

        })
    }


    fun publishReaction(clubId: String, roomId: String, reaction: String) {
        if (mqttClient?.isConnected() == true) {
            val topic = "/be/lobby_reaction/$clubId/$roomId/"
            val reactionString: String =
                Gson().toJson(LobbyReactionData(userId = getProfileId(), reaction = reaction))
            mqttClient?.publishOnConnected(topic, reactionString, 1, false, publishListener)
        }
    }

    fun publishSentMessage(clubId: String, roomId: String, chatData: ChatData) {
        if (mqttClient?.isConnected() == true) {
            val topic = "/be/chat/$clubId/$roomId/"
            val reactionString: String = Gson().toJson(chatData)
            mqttClient?.publishOnConnected(topic, reactionString, 1, false, publishListener)
        }
    }

    fun publishZapSeen(zapId: String, zapTimestamp: Long) {
        val topic = "/api/v2/zaps/feed/friends"
        val reactionString: String =
            Gson().toJson(ZapSeenMetadata(getUserId(), getProfileId(), ZapInfo(zapId, zapTimestamp)))
        getClient().publish(topic, reactionString, publishListener,context)
    }

    val publishListener: IMqttActionListener = object : IMqttActionListener {
        override fun onSuccess(asyncActionToken: IMqttToken?) {
            Log.d(TAG, "onSuccess: publishSentMessage ${asyncActionToken?.isComplete}")
        }

        override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
            Log.e(TAG, "onFailure: publishSentMessage", exception)
        }

    }

    fun getUserId() = AuthPrefsUtil.getUserId()
    fun getProfileId() = AuthPrefsUtil.getPrimaryClubId()

    companion object {
        const val TAG = "MQTTClient"
    }


}