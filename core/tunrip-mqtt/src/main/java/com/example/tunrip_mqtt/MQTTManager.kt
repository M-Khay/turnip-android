package com.example.tunrip_mqtt

import android.content.Context
import android.util.Log
import androidx.annotation.Keep
import com.example.tunrip_mqtt.data.ChatData
import com.example.tunrip_mqtt.data.HeartBeatData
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

@Keep
sealed class Topic(val topic: String) {
    @Keep
    data class RoomMetaData(val roomId: String) : Topic("/comm/$roomId/meta")
    @Keep
    object HeartBeat : Topic("/be/hb/")
}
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

    fun emitHeartBeat(context: Context,
                      userName: String,
                      token: String,data: HeartBeatData) {
        if (mqttClient?.isConnected() == true) {
            val topic = Topic.HeartBeat.topic
            val heartBeatData : String= Gson().toJson(data)

            mqttClient?.publish(topic,heartBeatData, object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken?) {
                    Log.d(TAG, "onSuccess: emitRoomHeartBeat $topic")
                }

                override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                    Log.d(TAG, "onFailure: emitRoomHeartBeat")
                }

            },context)
        } /*else {
            getClient().connect(userName, token, object : MqttCallback {
                override fun connectionLost(cause: Throwable?) {
                }

                override fun messageArrived(topic: String?, message: MqttMessage?) {
                }

                override fun deliveryComplete(token: IMqttDeliveryToken?) {
                }
            },
            object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken?) {
                }

                override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                }
            }, context)
            Log.d(TAG, " emitRoomHeartBeat mqtt not connected")
        }*/
    }

    fun subscribeForRoomMetaData(
        context: Context,
        userName: String,
        token: String,
        roomId: String,
        callback: MqttCallback
    ) {
        val topic = Topic.RoomMetaData(roomId).topic
        getClient().subscribe(topic,callback, context)

    }

    fun unSubscribeForRoomMetaData(
        roomId: String,
    ) {

        val topic = Topic.RoomMetaData(roomId).topic
        mqttClient?.unsubscribe(topic, object : IMqttActionListener {
            override fun onSuccess(asyncActionToken: IMqttToken?) {
                Log.d(TAG, "onSuccess: $topic")
            }

            override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                Log.d(TAG, "onFailure: ")
            }

        })
    }

    fun publishZapSeen(zapId: String, zapTimestamp: Long, feed : String, swipeFromZapId : String, chainId : String) {
        val topic = "/be/zaps/seen"
        val reactionString: String = Gson().toJson(ZapSeenMetadata(getUserId(), getProfileId(), ZapInfo(zapId, zapTimestamp,swipeFromZapId,chainId), source =  feed))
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

    fun subscribeForNewZaps(
        profileId: String,
        callback: MqttCallback
    ) {
        val topic = "/comm/$profileId/zaps"
        getClient().subscribe(topic,callback, context)
    }

    fun unSubscribeForNewZaps(
        profileId: String,
    ) {

        val topic = "/comm/$profileId/zaps"
        mqttClient?.unsubscribe(topic, object : IMqttActionListener {
            override fun onSuccess(asyncActionToken: IMqttToken?) {
                Log.d(TAG, "onSuccess: $topic")
            }

            override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                Log.d(TAG, "onFailure: ")
            }

        })
    }

    fun getUserId() = AuthPrefsUtil.getUserId()
    fun getProfileId() = AuthPrefsUtil.getPrimaryClubId()

    companion object {
        const val TAG = "MQTTClient"
    }


}