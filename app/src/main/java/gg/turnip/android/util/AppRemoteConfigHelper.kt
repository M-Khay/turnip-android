package gg.turnip.android.util

import com.example.remote_configs.TurnipRemoteConfigs
import com.example.remote_configs.impl.TurnipRemoteConfigsApi
import gg.turnip.platform.TurnipPlatformApiImpl

object AppRemoteConfigHelper {

    private val remoteConfigs: TurnipRemoteConfigs? =
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRemoteConfigsApi::class.java)?.getConfigs()

    fun getBoolean(key: String): Boolean? = remoteConfigs?.getBoolean(key)

    fun getString(key: String): String? = remoteConfigs?.getString(key)

    fun getLong(key: String): Long? = remoteConfigs?.getLong(key)

    fun getDouble(key: String): Double? = remoteConfigs?.getDouble(key)

}

const val KEY_DEFAULT_PROFILE_IMAGE_LIST = "default_profile_images_list"
const val KEY_TURNIP_INTRO_VIDEO = "ob_video_url"
