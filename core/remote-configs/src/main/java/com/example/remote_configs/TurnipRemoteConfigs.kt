package com.example.remote_configs

import android.content.Context
import androidx.annotation.NonNull
import com.google.android.gms.tasks.OnCompleteListener
import com.google.android.gms.tasks.Task
import com.google.firebase.BuildConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings


private const val FETCH_TIMEOUT = 5
private const val FETCH_INTERVAL = 30*60*1000
private const val FETCH_INTERVAL_DEBUG = 5*60*1000
private const val CONFIGS_CACHE = 12*60*1000

class TurnipRemoteConfigs {

    private val remoteConfig : FirebaseRemoteConfig = FirebaseRemoteConfig.getInstance()
    private val configSettings : FirebaseRemoteConfigSettings = FirebaseRemoteConfigSettings.Builder()
        .setFetchTimeoutInSeconds(FETCH_TIMEOUT.toLong())
        .setMinimumFetchIntervalInSeconds(if (BuildConfig.DEBUG)  FETCH_INTERVAL_DEBUG.toLong() else FETCH_INTERVAL.toLong())
        .build()

    init {
        remoteConfig.setDefaultsAsync(R.xml.remote_configs_defaults)
        remoteConfig.setConfigSettingsAsync(configSettings)
    }

    private fun getCacheExpiration(): Long {
        return if (BuildConfig.DEBUG) 0 else CONFIGS_CACHE.toLong()
    }

}