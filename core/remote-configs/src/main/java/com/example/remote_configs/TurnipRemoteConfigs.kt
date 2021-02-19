package com.example.remote_configs

import android.util.Log
import com.google.firebase.BuildConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.google.firebase.remoteconfig.FirebaseRemoteConfigValue


private const val FETCH_TIMEOUT = 5
private const val FETCH_INTERVAL = 30*60*1000
private const val FETCH_INTERVAL_DEBUG = 1*60*1000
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
        fetchActivate()
    }

    private fun getCacheExpiration(): Long {
        return if (BuildConfig.DEBUG) 0 else CONFIGS_CACHE.toLong()
    }

    private fun fetchActivate() {
        remoteConfig.fetchAndActivate().addOnCompleteListener { isComplete ->
            Log.d(TAG, "### Firebase Remote config success $isComplete")
        }
    }

    fun getBoolean(key : String) : Boolean = remoteConfig.getBoolean(key)

    fun getString(key: String) : String = remoteConfig.getString(key)

    fun getLong(key: String) : Long = remoteConfig.getLong(key)

    fun getDouble(key: String) : Double= remoteConfig.getDouble(key)

    fun getValue(key: String) : FirebaseRemoteConfigValue = remoteConfig.getValue(key)

    companion object {
        const val TAG = "TurnipRemoteConfigs"
    }

}