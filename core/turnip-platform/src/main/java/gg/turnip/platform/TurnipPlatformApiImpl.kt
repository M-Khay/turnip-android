package gg.turnip.platform

import androidx.annotation.Keep

@Keep
object TurnipPlatformApiImpl: TurnipPlatformApi {
    override fun getApp(): App {
        return App
    }
}