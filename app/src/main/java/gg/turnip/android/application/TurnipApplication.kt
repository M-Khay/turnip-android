package gg.turnip.android.application

import android.app.Application
import android.content.ContextWrapper
import com.facebook.stetho.Stetho
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.android.BuildConfig
import gg.turnip.android.util.App
import gg.turnip.api.StreamerApi
import gg.turnip.streamer.impl.StreamerApiImpl
import gg.turnip.streamer.utils.Prefs


class TurnipApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        App.setUpModuleAPI<StreamerApi>(StreamerApi::class.java, StreamerApiImpl())

        Stetho.initializeWithDefaults(this);

        //need to refractor it accordingly
        Prefs.Builder()
            .setContext(this)
            .setMode(ContextWrapper.MODE_PRIVATE)
            .setPrefsName(BuildConfig.APPLICATION_ID)
            .setUseDefaultSharedPreference(true)
            .build()

        setUpAnalytics()
    }

    private fun setUpAnalytics() {
        AnalyticsApiImpl().register(this)
    }
}