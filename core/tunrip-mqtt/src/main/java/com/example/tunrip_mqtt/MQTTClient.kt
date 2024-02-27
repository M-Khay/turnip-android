package com.example.tunrip_mqtt


import android.content.Context
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import gg.turnip.auth.util.AuthPrefsUtil
import info.mqtt.android.service.Ack
import info.mqtt.android.service.MqttAndroidClient
import org.eclipse.paho.client.mqttv3.IMqttActionListener
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken
import org.eclipse.paho.client.mqttv3.IMqttToken
import org.eclipse.paho.client.mqttv3.MqttCallback
import org.eclipse.paho.client.mqttv3.MqttConnectOptions
import org.eclipse.paho.client.mqttv3.MqttException
import org.eclipse.paho.client.mqttv3.MqttMessage

private const val TURNIP_HOST = "ssl://blackbird.turnip.gg:8883"

class MQTTClient {

    private var client : MqttAndroidClient? = null
    private val topicCallbackMap = mutableMapOf<String, MqttCallback>()

    private val mqttCallback: MqttCallback = object: MqttCallback {
        override fun connectionLost(cause: Throwable?) {
            for(callback in topicCallbackMap.values) {
                callback.connectionLost(cause)
            }
        }

        override fun messageArrived(topic: String?, message: MqttMessage?) {
            topicCallbackMap[topic]?.run {
                messageArrived(topic, message)
            }
        }

        override fun deliveryComplete(token: IMqttDeliveryToken?) {
            for(callback in topicCallbackMap.values) {
                callback.deliveryComplete(token)
            }
        }
    }

    fun connect(cbClient:   MqttCallback?,
                listener : IMqttActionListener,
                context : Context) {


        val options = MqttConnectOptions()
        val username = AuthPrefsUtil.getUserToken().toCharArray()
        options.keepAliveInterval = 60 //seconds
        options.isCleanSession = true
        options.isAutomaticReconnect = true
        options.isCleanSession = false
        options.userName = AuthPrefsUtil.getPrimaryClubName();
        options.password = username;


        try {
            val userId = FirebaseAuth.getInstance().currentUser?.uid ?: username
            client = MqttAndroidClient(
                context, TURNIP_HOST,AuthPrefsUtil.getPrimaryClubId(),
                Ack.AUTO_ACK
            )
            cbClient?.let {
                client?.setCallback(it)
            }
            client?.connect(options,null,listener)
            Log.d(TAG, "connect: clientID $userId")
        } catch (exception: MqttException) {
            Log.e(TAG, "onFailure: ${exception.localizedMessage}",exception )
        }
    }

    fun subscribe(
        topic: String,
        callback: MqttCallback,
        context: Context
    ) {
        Log.d(TAG, "subscribe: $topic")
        topicCallbackMap.put(topic, callback)
        if (client?.isConnected == true) {
            subscribeOnConnected(topic)
        } else {
            try {
                connect(mqttCallback, object : IMqttActionListener {
                    override fun onSuccess(asyncActionToken: IMqttToken?) {
                        Log.e(TAG, "onSuccess: subscribe: $topic" )
                        subscribeOnConnected(topic)
                    }

                    override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                        Log.e(TAG, "onFailure: ${exception?.localizedMessage}",exception )
                    }
                }, context)
            } catch (e: MqttException) {
                e.printStackTrace()
            }
        }
    }

    private fun subscribeOnConnected(topic: String) {
        if (isConnected()) {
            client?.subscribe(topic, 1, null, object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken?) {
                    Log.d(TAG, "subscribeOnConnected onSuccess: $asyncActionToken")
                }

                override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                    Log.e(TAG, "onFailure: ${exception?.localizedMessage}",exception)
                }
            })
        }
    }

    fun unsubscribe(topic: String, cbUnsubscribe:  IMqttActionListener) {
        Log.d(TAG, "unsubscribe: $topic")
        try {
            topicCallbackMap.remove(topic)
            if (isConnected()) {
                client?.unsubscribe(topic)
            }
        } catch (e: MqttException) {
            e.printStackTrace()
        }
    }

    fun isConnected() : Boolean = client?.isConnected == true

    fun publishOnConnected(topic:      String,
                           msg:        String,
                           qos:        Int                 = 1,
                           retained:   Boolean             = false,
                           cbPublish:  IMqttActionListener) {
        try {
            val message = MqttMessage()
            message.payload = msg.toByteArray()
            message.qos = qos
            message.isRetained = retained
            client?.publish(topic, message,null,cbPublish)
        } catch (e: MqttException) {
            e.printStackTrace()
        }
    }

    fun publish(
        topic: String,
        msg: String,
        cbPublish: IMqttActionListener,
        context: Context
    ) {
        if (client?.isConnected == true) {
            publishOnConnected(topic = topic,msg = msg,cbPublish = cbPublish)
        } else {
            try {
                connect(mqttCallback, object : IMqttActionListener {
                    override fun onSuccess(asyncActionToken: IMqttToken?) {
                        publishOnConnected(topic = topic,msg = msg,cbPublish = cbPublish)
                    }
                    override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                        Log.e(TAG, "onFailure: ${exception?.localizedMessage}",exception )
                    }
                }, context)
            } catch (e: MqttException) {
                e.printStackTrace()
            }
        }
    }

    fun disconnect(cbDisconnect: IMqttActionListener) {
        try {
            client?.disconnect()
        } catch (e: MqttException) {
            e.printStackTrace()
        }
    }


    companion object {
        const val TAG = "MQTTClient"
    }
}