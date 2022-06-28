package com.example.tunrip_mqtt

import android.content.Context
import android.util.Log
import com.example.tunrip_mqtt.data.LobbyReactionData
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import org.eclipse.paho.client.mqttv3.IMqttActionListener
import org.eclipse.paho.client.mqttv3.IMqttToken
import org.eclipse.paho.client.mqttv3.MqttCallback
import java.util.*

const val VERSION = "0.1"

object MQTTManager {
    private const val TURNIP_HOST = "ssl://blackbird.turnip.gg:8883"

    var mqttClient : MQTTClient? = null

    private fun getClient(context: Context,
                          clientID: String) : MQTTClient {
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
        getClient(context, UUID.randomUUID().toString()).subscribe(topic,userName,token,callback ,context)
    }

    fun unSubscribeForAudioRoomReactions(
        roomId: String,
        clubId:String,
    ) {
        if (mqttClient?.isConnected == true) {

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
    }


    fun publishReaction(clubId: String, roomId: String,reaction : String, userId: String) {
        if (mqttClient?.isConnected == true) {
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





    const val TAG = "MQTTClient"


}