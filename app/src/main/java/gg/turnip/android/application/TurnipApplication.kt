package gg.turnip.android.application

import android.app.Application
import android.content.ContextWrapper
import android.provider.Settings
import android.util.Log
import com.appsflyer.AppsFlyerConversionListener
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
import com.example.turnip_media_creator.database.MediaCreatorDatabaseClient
import com.facebook.stetho.Stetho
import com.google.gson.Gson
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.impl.TurnipRoomAPI
import com.rooms.impl.TurnipRoomAPIImpl
import com.rooms.zapApi.TurnipZapApi
import com.rooms.zapApi.TurnipZapApiImpl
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
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.auth.util.AuthUtils
import gg.turnip.auth.util.Prefs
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
import gg.turnip.permission.util.PermissionPrefs
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.realtime.TurnipRealTimeApiImpl
import gg.turnip.streamer.db.StreamerDatabaseClient
import gg.turnip.streamer.impl.StreamerApiImpl
import gg.turnip.streamer.network.remote.InternetService
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Constants.Analytics.LOW_MEMORY
import gg.turnip.streamer.utils.Constants.HAS_SET_ACQUISITION_DATA_ON_MIXPANEL
import gg.turnip.streamer.utils.LogoutAgnosticPrefs
import gg.turnip.tunrip_rooms_api.RoomsApi
import org.json.JSONObject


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
            setUpModuleAPI(TurnipMqttAPI::class.java, TurnipMQTTApiImpl(applicationContext))
            setUpModuleAPI(MediaCreatorAPI::class.java, MediaCreatorAPIImpl())
            setUpModuleAPI(AppApi::class.java, AppApiImpl())
            setUpModuleAPI(TurnipZapApi::class.java, TurnipZapApiImpl())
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
        Prefs.Builder()
            .setContext(this)
            .setMode(MODE_PRIVATE)
            .setPrefsName(BuildConfig.APPLICATION_ID)
            .setUseDefaultSharedPreference(true)
            .build()
        
        PermissionPrefs.Builder()
            .setContext(this)
            .setMode(ContextWrapper.MODE_PRIVATE)
            .setPrefsName("Permission" + BuildConfig.APPLICATION_ID)
            .setUseDefaultSharedPreference(true)
            .build()
        
        LogoutAgnosticPrefs.build(this)
        
        setUpAnalytics()
        configureAppsFlyer()
        
        // Initialize DB
        StreamerDatabaseClient.initStreamerDatabase(this)
        TurnipRoomDatabaseClient.initTurnipRoomDatabase(this)
        MediaCreatorDatabaseClient.initMediaCreatorDatabase(this)
        loggedInSessionCount()
        InternetService.initializeWithApplicationContext(applicationContext)
    }
    
    private fun configureAppsFlyer() {
        AppsFlyerLib.getInstance().setDebugLog(true)
        AppsFlyerLib.getInstance()
            .setOneLinkCustomDomain("p.turnip.gg", "invite.turnip.gg", "zaps.turnip.gg")
        AppsFlyerLib.getInstance().setMinTimeBetweenSessions(0)
        AppsFlyerLib.getInstance().setAndroidIdData(
            Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID)
        )
        AppsFlyerLib.getInstance().setCustomerUserId(AuthPrefsUtil.getUserId().ifEmpty { AnalyticsApiImpl.getMixpanelUserId() })
        AppsFlyerLib.getInstance().init(APPS_FLYER_API, appsflyerConversionListener, this)
        AppsFlyerLib.getInstance().start(this, APPS_FLYER_API,object : AppsFlyerRequestListener {
            override fun onSuccess() {
                TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)
                    ?.trackOnMixpanel(
                        Constants.APPSFLYER_ID_EVENT,
                        JSONObject().put("appsflyer_id", AppsFlyerLib.getInstance().getAppsFlyerUID(this@TurnipApplication)))
            }

            override fun onError(p0: Int, p1: String) {
                TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)
                    ?.trackOnMixpanel(
                        Constants.APPSFLYER_ERROR_EVENT,
                        JSONObject()
                            .also {
                                it.put("error_type", "failed_start")
                                it.put(("error_code"), p0.toString())
                                it.put("error_message",p1)
                            }
                    )
            }

        })

        TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)
            ?.trackOnMixpanel(
                Constants.APPSFLYER_START_CALLED,
                JSONObject().also {
                    it.put("appsflyer_id", AppsFlyerLib.getInstance().getAppsFlyerUID(this@TurnipApplication))
                }
            )
    }
    
    
    val appsflyerConversionListener = object : AppsFlyerConversionListener {
        override fun onConversionDataSuccess(p0: MutableMap<String, Any>?) {
            Log.d(TAG, "onConversionDataSuccess: $p0")
            val copyObject = JSONObject()
            p0?.forEach { (key, value) ->
                if (value != null && key != null) {
                    copyObject.put(key, value.toString())
                }
            }
            val gcdDataEmpty = p0.isNullOrEmpty()
            val mixPanelTrackerProperties = JSONObject()
            if (gcdDataEmpty.not())
                mixPanelTrackerProperties.put(Constants.APPSFLYER_ACQUISITION_DATA, copyObject)
            mixPanelTrackerProperties.put(Constants.GCD_DATA_EMPTY, gcdDataEmpty)
            mixPanelTrackerProperties.put("profile_id", AuthPrefsUtil.getPrimaryClubId())
            mixPanelTrackerProperties.put("user_id", AuthPrefsUtil.getUserId())
            mixPanelTrackerProperties.put("appsflyer_id", AppsFlyerLib.getInstance().getAppsFlyerUID(baseContext))
            TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)
                ?.trackOnMixpanel(
                    Constants.APPSFLYER_GCD_RESPONSE,
                    mixPanelTrackerProperties
                )
            Prefs.putBoolean(Constants.GCD_CALL_BACK_RECEIVED, true)
            Prefs.putString(Constants.APPSFLYER_ACQUISITION_DATA, copyObject.toString())
            Prefs.putString(Constants.CONVERSION_DATA, Gson().toJson(p0))
            setUserPropertiesOnMixpanelIfNotAlready()
        }
        
        
        private fun setUserPropertiesOnMixpanelIfNotAlready() {
            if(Prefs.getBoolean(HAS_SET_ACQUISITION_DATA_ON_MIXPANEL,true).not()) {
                val acquisitionData = Prefs.getString(Constants.APPSFLYER_ACQUISITION_DATA)
                if (acquisitionData.isEmpty().not()) {
                    val userProperties = JSONObject(acquisitionData)
                    TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)
                        ?.setMixPanelUserObjectOnce(
                            JSONObject().put(
                                "acquisition_data",
                                userProperties
                            )
                        )
                }
            }
        }
        override fun onConversionDataFail(p0: String?) {
            TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)
                ?.trackOnMixpanel(
                    Constants.APPSFLYER_ERROR_EVENT,
                    JSONObject()
                        .also {
                            it.put("error_type", "onConversionDataFail")
                            it.put(("error_message"), p0.toString())
                        }
                )
        }
        
        override fun onAppOpenAttribution(p0: MutableMap<String, String>?) {
            Log.d(TAG, "onAppOpenAttribution: $p0")
        }
        
        override fun onAttributionFailure(p0: String?) {
            TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)
                ?.trackOnMixpanel(
                    Constants.APPSFLYER_ERROR_EVENT,
                    JSONObject()
                        .also {
                            it.put("error_type", "onAttributionFailure")
                            it.put(("error_message"), p0.toString())
                        }
                )
        }
        
    }
    
    private fun loggedInSessionCount() {
        // check if user is signedIn
        if (AuthUtils.isUserTokenPresent()) {
            var sessionCount = Prefs.getInt(Constants.SESSION_COUNT, 0)
            sessionCount++
            Prefs.putInt(Constants.SESSION_COUNT, sessionCount)
        }
    }
    
    private fun setUpAnalytics() {
        AnalyticsApiImpl.register(this)
    }
    
    override fun onLowMemory() {
        super.onLowMemory()
        TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)?.track(this, LOW_MEMORY)
    }


    companion object {
        const val TAG = "TurnipApplication"
        const val APPS_FLYER_API = "sZVF57RuvPVuSyjhpY5TmE"
    }
}