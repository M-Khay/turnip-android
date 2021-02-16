package com.example.remote_configs.impl

import com.example.remote_configs.TurnipRemoteConfigs

class TurnipRemoteConfigsImpl : TurnipRemoteConfigsApi {

    override fun getConfigs(): TurnipRemoteConfigs {
        return TurnipRemoteConfigs()
    }
}