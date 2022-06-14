package com.example.tunrip_mqtt

import android.content.Context

object MQTTManager {

    var mqttClient : MQTTClient? = null

    fun getClient(context: Context?,
                  serverURI: String,
                  clientID: String) : MQTTClient {
         if (mqttClient == null) {
             mqttClient = MQTTClient(context,serverURI,clientID)
         }
        return mqttClient!!
    }


}