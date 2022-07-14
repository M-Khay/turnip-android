package gg.turnip.streamer.utils

import com.example.remote_configs.TurnipRemoteConfigs
import com.example.remote_configs.impl.TurnipRemoteConfigsApi
import gg.turnip.platform.TurnipPlatformApiImpl

object StreamerRemoteConfig {

    private val remoteConfigs : TurnipRemoteConfigs? = TurnipPlatformApiImpl.getApp().getAPI(
        TurnipRemoteConfigsApi::class.java)?.getConfigs()

    fun getBoolean(key:String) : Boolean? = remoteConfigs?.getBoolean(key)

    fun getString(key: String) : String? = remoteConfigs?.getString(key)

    fun getLong(key: String) : Long? = remoteConfigs?.getLong(key)

    fun getDouble(key: String) : Double? = remoteConfigs?.getDouble(key)

}

const val KEY_STREAM_ANNOUNCEMENT = "stream_announcement"
const val KEY_STREAM_ANNOUNCEMENT_TITLE = "stream_announcement_title"
const val KEY_STREAM_ANNOUNCEMENT_TYPE = "stream_announcement_type"
const val KEY_STREAM_MIC_MIXING_FACTOR = "stream_mic_mix_factor"
const val KEY_STREAM_INTERNAL_MIXING_FACTOR = "stream_internal_mix_factor"
const val KEY_PAYMENT_CHARGE_TEXT = "payment_charge_text"
const val KEY_SUGGESTED_ROOM_NAME_LIST = "suggested_room_names_list"
const val KEY_USER_COUNTRY = "user_country"
const val SOFT_UPDATE_COOLDOWN = "soft_update_cooldown_min"