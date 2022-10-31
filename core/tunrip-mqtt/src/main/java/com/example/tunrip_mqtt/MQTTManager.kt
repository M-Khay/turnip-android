package com.example.tunrip_mqtt

import android.content.Context
import android.util.Log
import com.example.tunrip_mqtt.data.ChatData
import com.example.tunrip_mqtt.data.HeartBeatData
import com.example.tunrip_mqtt.data.LobbyReactionData
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import org.eclipse.paho.client.mqttv3.*
import java.util.*

const val VERSION = "0.1"
const val PLATFORM = "Android"

sealed class Topic(val topic: String) {
    data class RoomMetaData(val roomId: String) : Topic("/comm/$roomId/meta")
    object HeartBeat : Topic("/be/hb/")
}

object MQTTManager {

    var mqttClient : MQTTClient? = null

    private fun getClient() : MQTTClient {
         if (mqttClient == null) {
             mqttClient = MQTTClient()
         }
        return mqttClient!!
    }

    fun subscribeForAudioRoomReactions(
        context: Context,
        userName: String,
        token: String,
        roomId: String,
        clubId: String,
        callback: MqttCallback
    ) {
        val topic = "/comm/$clubId/$roomId/lobby_reaction"
        getClient().subscribe(topic,userName,token,callback ,context)
    }

    fun unSubscribeForAudioRoomReactions(
        roomId: String,
        clubId:String,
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


    fun publishReaction(clubId: String, roomId: String,reaction : String, userId: String) {
        if (mqttClient?.isConnected() == true) {
            val topic = "/be/lobby_reaction/$clubId/$roomId/"
            val reactionString : String= Gson().toJson(LobbyReactionData(userId = userId,reaction = reaction))
            mqttClient?.publish(topic,reactionString,1, false,object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken?) {
                    Log.d(TAG, "onSuccess: publishReaction $topic")
                }

                override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                    Log.d(TAG, "onFailure: publishReaction")
                }

            })
        }
    }

    fun publishSentMessage(clubId: String, roomId: String, chatData: ChatData) {
        if (mqttClient?.isConnected() == true) {
            val topic = "/be/chat/$clubId/$roomId/"
            val reactionString : String= Gson().toJson(chatData)
            mqttClient?.publish(topic,reactionString,1, false,object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken?) {
                    Log.d(TAG, "onSuccess: publishSentMessage $topic")
                }

                override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                    Log.d(TAG, "onFailure: publishSentMessage")
                }

            })
        }
    }

    fun emitHeartBeat(context: Context,
                      userName: String,
                      token: String,data: HeartBeatData) {
        if (true || mqttClient?.isConnected() == true) {
            val topic = Topic.HeartBeat.topic
            val heartBeatData : String= Gson().toJson(data)
            mqttClient?.publish(topic,heartBeatData,1, false,object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken?) {
                    Log.d(TAG, "onSuccess: emitRoomHeartBeat $topic")
                }

                override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                    Log.d(TAG, "onFailure: emitRoomHeartBeat")
                }

            })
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
        getClient().subscribe(topic,userName,token,callback ,context)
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





    const val TAG = "MQTTClient"


}