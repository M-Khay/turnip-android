package com.example.tunrip_mqtt


import android.content.Context
import android.util.Log
import org.eclipse.paho.android.service.MqttAndroidClient
import org.eclipse.paho.client.mqttv3.*
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence

class MQTTClient() {

    private lateinit var client : MqttAndroidClient

    var isConnected = false

    fun connect(username:   String,
                password:   String,
                cbClient:   MqttCallback,
                listener : IMqttActionListener,
                context : Context) {


        val options = MqttConnectOptions()
        options.keepAliveInterval = 60 //seconds
        options.isCleanSession = true
        options.isAutomaticReconnect = true
        options.isCleanSession = false
        options.userName = username;
        options.password = password.toCharArray();

        try {
            client = MqttAndroidClient(
                context, "ssl://blackbird.turnip.gg:8883", MqttAsyncClient.generateClientId(),
                MemoryPersistence(), MqttAndroidClient.Ack.AUTO_ACK
            )
            client.setCallback(cbClient)

            client.connect(options,null,listener)
        } catch (exception: MqttException) {
            isConnected = false
            Log.e(TAG, "onFailure: ${exception.localizedMessage}",exception )
        }
    }

    fun subscribe(
        topic: String,
        userName: String,
        token: String,
        callback: MqttCallback,
        context: Context
    ) {
        try {

            if (!isConnected) {
                connect(userName,token,callback, object : IMqttActionListener {
                    override fun onSuccess(asyncActionToken: IMqttToken?) {
                        isConnected = true
                        subscribeOnConnected(topic)

                    }

                    override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                        isConnected = false
                        Log.e(TAG, "onFailure: ${exception?.localizedMessage}",exception )
                    }
                }, context)
            } else {
                subscribeOnConnected(topic)
            }

        } catch (e: MqttException) {
            e.printStackTrace()
        }
    }

    private fun subscribeOnConnected(topic: String) {
        client.subscribe(topic, 1, null, object : IMqttActionListener {
            override fun onSuccess(asyncActionToken: IMqttToken?) {
                Log.d(TAG, "subscribeOnConnected onSuccess: $asyncActionToken")
            }

            override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                Log.e(TAG, "onFailure: ${exception?.localizedMessage}",exception)
            }


        })
    }

    fun unsubscribe(topic:          String,
                    cbUnsubscribe:  IMqttActionListener) {
        try {
            client.unsubscribe(topic)
        } catch (e: MqttException) {
            e.printStackTrace()
        }
    }

    fun publish(topic:      String,
                msg:        String,
                qos:        Int                 = 1,
                retained:   Boolean             = false,
                cbPublish:  IMqttActionListener) {
        try {
            val message = MqttMessage()
            message.payload = msg.toByteArray()
            message.qos = qos
            message.isRetained = retained
            client.publish(topic, message)
        } catch (e: MqttException) {
            e.printStackTrace()
        }
    }

    fun disconnect(cbDisconnect: IMqttActionListener) {
        try {
            client.disconnect()
        } catch (e: MqttException) {
            e.printStackTrace()
        }
        isConnected = false
    }


    companion object {
        const val TAG = "MQTTClient"
    }
}