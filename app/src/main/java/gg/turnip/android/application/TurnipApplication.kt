package gg.turnip.android.application

import android.app.Application
import android.content.ContextWrapper
import android.util.Log
import androidx.annotation.NonNull
import androidx.core.content.PackageManagerCompat.LOG_TAG
import com.appsflyer.AppsFlyerLib
import com.appsflyer.attribution.AppsFlyerRequestListener
import com.example.remote_configs.impl.TurnipRemoteConfigsApi
import com.example.remote_configs.impl.TurnipRemoteConfigsImpl
import com.example.tunrip_mqtt.TurnipMQTTApiImpl
import com.example.tunrip_mqtt.TurnipMqttAPI
import com.example.turnip_audio.TurnipAudioApi
import com.example.turnip_audio.TurnipAudioImpl
import com.example.turnip_media_creator.api.MediaCreatorAPI
import com.example.turnip_media_creator.api.MediaCreatorAPIImpl
import com.facebook.stetho.Stetho
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.impl.TurnipRoomAPI
import com.rooms.impl.TurnipRoomAPIImpl
import com.rooms.zapApi.TurnipZapApi
import com.rooms.zapApi.TurnipZapApiImpl
import gg.turnip.streamer.network.remote.InternetService
import gg.turnip.analytics.AnalyticsApi
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.android.AppApi
import gg.turnip.android.BuildConfig
import gg.turnip.android.attributionpartner.AttributionApi
import gg.turnip.android.attributionpartner.AttributionApiImpl
import gg.turnip.android.impl.AppApiImpl
import gg.turnip.android.recorder.ScreenRecorderApiImpl
import gg.turnip.android.recorder_api.ScreenRecorderApi
import gg.turnip.api.StreamerApi
import gg.turnip.app.update.AppUpdateApi
import gg.turnip.app.update.AppUpdateApiImpl
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.crash_reporting.TurnipCrashReportingApiImpl
import gg.turnip.in_app_notification.InAppNotificationApi
import gg.turnip.in_app_notification.InAppNotificationApiImpl
import gg.turnip.payments.api.TurnipPaymentsApi
import gg.turnip.payments.api.TurnipPaymentsImpl
import gg.turnip.performance.monitoring.TurnipPerformanceMonitoringApi
import gg.turnip.performance.monitoring.TurnipPerformanceMonitoringApiImpl
import gg.turnip.permission.handler.TurnipPermissionApi
import gg.turnip.permission.handler.TurnipPermissionApiImpl
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.realtime.TurnipRealTimeApiImpl
import gg.turnip.streamer.db.StreamerDatabaseClient
import gg.turnip.streamer.impl.StreamerApiImpl
import gg.turnip.auth.util.AuthUtils
import gg.turnip.auth.util.Prefs
import gg.turnip.permission.util.PermissionPrefs
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Constants.Analytics.LOW_MEMORY
import gg.turnip.streamer.utils.LogoutAgnosticPrefs
import gg.turnip.tunrip_rooms_api.RoomsApi


class TurnipApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        TurnipPlatformApiImpl.getApp().apply {
            setUpModuleAPI<StreamerApi>(StreamerApi::class.java, StreamerApiImpl())
            setUpModuleAPI<TurnipCrashReportingApi>(
                TurnipCrashReportingApi::class.java,
                TurnipCrashReportingApiImpl()
            )
            setUpModuleAPI<TurnipRealTimeApi>(
                TurnipRealTimeApi::class.java,
                TurnipRealTimeApiImpl()
            )
            setUpModuleAPI<AppUpdateApi>(
                AppUpdateApi::class.java,
                AppUpdateApiImpl(this@TurnipApplication)
            )
            setUpModuleAPI(AnalyticsApi::class.java, AnalyticsApiImpl)
            setUpModuleAPI(
                TurnipPerformanceMonitoringApi::class.java,
                TurnipPerformanceMonitoringApiImpl()
            )
            setUpModuleAPI(AttributionApi::class.java, AttributionApiImpl(applicationContext))
            setUpModuleAPI(TurnipRoomAPI::class.java, TurnipRoomAPIImpl())
            setUpModuleAPI(RoomsApi::class.java, TurnipRoomAPIImpl())
            setUpModuleAPI(TurnipPermissionApi::class.java, TurnipPermissionApiImpl())
            setUpModuleAPI(TurnipRemoteConfigsApi::class.java, TurnipRemoteConfigsImpl())
            setUpModuleAPI(TurnipAudioApi::class.java, TurnipAudioImpl())
            setUpModuleAPI(TurnipPaymentsApi::class.java, TurnipPaymentsImpl())
            setUpModuleAPI(InAppNotificationApi::class.java, InAppNotificationApiImpl())
            setUpModuleAPI(ScreenRecorderApi::class.java, ScreenRecorderApiImpl(applicationContext))
            setUpModuleAPI(TurnipMqttAPI::class.java,TurnipMQTTApiImpl(applicationContext))
            setUpModuleAPI(MediaCreatorAPI::class.java,MediaCreatorAPIImpl())
            setUpModuleAPI(AppApi::class.java,AppApiImpl())
            setUpModuleAPI(TurnipZapApi::class.java,TurnipZapApiImpl())
        }

        if (BuildConfig.DEBUG) Stetho.initializeWithDefaults(this)

        //need to refactor it accordingly
        Prefs.Builder()
            .setContext(this)
            .setMode(ContextWrapper.MODE_PRIVATE)
            .setPrefsName(BuildConfig.APPLICATION_ID)
            .setUseDefaultSharedPreference(true)
            .build()

        //need to refactor it accordingly
        gg.turnip.auth.util.Prefs.Builder()
            .setContext(this)
            .setMode(ContextWrapper.MODE_PRIVATE)
            .setPrefsName(BuildConfig.APPLICATION_ID)
            .setUseDefaultSharedPreference(true)
            .build()

        PermissionPrefs.Builder()
            .setContext(this)
            .setMode(ContextWrapper.MODE_PRIVATE)
            .setPrefsName("Permission"+ BuildConfig.APPLICATION_ID)
            .setUseDefaultSharedPreference(true)
            .build()

        LogoutAgnosticPrefs.build(this)

        // Initialize DB
        StreamerDatabaseClient.initStreamerDatabase(this)
        TurnipRoomDatabaseClient.initTurnipRoomDatabase(this)

        setUpAnalytics()
        loggedInSessionCount()
        InternetService.initializeWithApplicationContext(applicationContext)

        Log.d(TAG, "onCreate: STARTINGGGG")

        AppsFlyerLib.getInstance().setDebugLog(true)

        AppsFlyerLib.getInstance().init("yr7cMFsyJwo8eLMKe6KjAd", null, this)

        AppsFlyerLib.getInstance().start(this, "yr7cMFsyJwo8eLMKe6KjAd", object : AppsFlyerRequestListener {

            override fun onSuccess() {
                Log.d(TAG, "Launch sent successfully, got 200 response code from server");
            }

            override fun onError(p0: Int, p1: String) {
                Log.d(TAG, "Launch failed to be sent:\n" +
                        "Error code: " + p0 + "\n"
                        + "Error description: " + p1);            }
        })



        //if (BuildConfig.DEBUG)
        //    Branch.enableTestMode()
        // Branch object initialization
//        Branch.getAutoInstance(this).enableFacebookAppLinkCheck();

    }

    private fun loggedInSessionCount() {
        // check if user is signedIn
        if(AuthUtils.isUserTokenPresent()) {
            var sessionCount = Prefs.getInt(Constants.SESSION_COUNT, 0)
            sessionCount++
            Prefs.putInt(Constants.SESSION_COUNT, sessionCount)
        }
    }

    private fun setUpAnalytics() {
        if (Prefs.getBoolean(Constants.OPT_IN_ZAP,false)){
            AnalyticsApiImpl.register(this)
        }
    }

    override fun onLowMemory() {
        super.onLowMemory()
        TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)?.track(this, LOW_MEMORY)
    }

    companion object {
        const val TAG = "TurnipApplication"
    }
}