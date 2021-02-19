package com.example.remote_configs.impl

import com.example.remote_configs.TurnipRemoteConfigs

class TurnipRemoteConfigsImpl : TurnipRemoteConfigsApi {

    val remoteConfigs =  lazy { TurnipRemoteConfigs() }

    override fun getConfigs(): TurnipRemoteConfigs {
        return remoteConfigs.value
    }
}