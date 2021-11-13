package gg.turnip.streamer.service

import android.content.Intent
import gg.turnip.streamer.BuildConfig
import gg.turnip.streamer.StreamerNavHostFragment.Companion.RTMP_URL

fun Intent.getRTMUrl() : String = if(BuildConfig.BUILD_TYPE == "local") "rtmp://${BuildConfig.IP_LOCAL_SERVER}/live/test" else this.getStringExtra(RTMP_URL)!!