package gg.turnip.android.application

import android.app.Application
import gg.turnip.android.util.App
import gg.turnip.api.StreamerApi
import gg.turnip.streamer.impl.StreamerApiImpl

class TurnipApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        App.setUpModuleAPI<StreamerApi>(StreamerApi::class.java, StreamerApiImpl())
    }
}