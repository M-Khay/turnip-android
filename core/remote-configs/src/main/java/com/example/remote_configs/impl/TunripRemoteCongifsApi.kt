package com.example.remote_configs.impl

import com.example.remote_configs.TurnipRemoteConfigs

interface TurnipRemoteConfigsApi {

    fun getConfigs() : TurnipRemoteConfigs
}