package gg.turnip.android.application

import android.app.Application
import android.content.ContextWrapper
import android.util.Log
import com.appsflyer.AppsFlyerConversionListener
import com.appsflyer.AppsFlyerLib
import com.appsflyer.deeplink.DeepLinkListener
import com.appsflyer.deeplink.DeepLinkResult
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
import gg.turnip.streamer.utils.LogoutAgnosticPrefs
import gg.turnip.tunrip_rooms_api.RoomsApi
import java.util.Objects


class TurnipApplication : Application() {

    var deferred_deep_link_processed_flag = false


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

        configureAppsFlyer()

    }

    private fun configureAppsFlyer() {
        val appsflyer = AppsFlyerLib.getInstance()

        appsflyer.setDebugLog(true)

        //appsflyer.setCustomerUserId(AuthPrefsUtil.getUserId())
        // Make sure you remove the following line when building to production
        // Make sure you remove the following line when building to production
        appsflyer.setMinTimeBetweenSessions(0)
        //set the OneLink template id for share invite links
        //set the OneLink template id for share invite links

        appsflyer.subscribeForDeepLink(DeepLinkListener { deepLinkResult ->
            val dlStatus = deepLinkResult.status
            if (dlStatus == DeepLinkResult.Status.FOUND) {
                Log.d(
                    TAG,
                    "Deep link found"
                )
            } else if (dlStatus == DeepLinkResult.Status.NOT_FOUND) {
                Log.d(
                    TAG,
                    "Deep link not found"
                )
                return@DeepLinkListener
            } else {
                // dlStatus == DeepLinkResult.Status.ERROR
                val dlError = deepLinkResult.error
                Log.d(
                    TAG,
                    "There was an error getting Deep Link data: $dlError"
                )
                return@DeepLinkListener
            }
            val deepLinkObj = deepLinkResult.deepLink
            try {
                Log.d(
                    TAG,
                    "The DeepLink data is: $deepLinkObj"
                )
            } catch (e: Exception) {
                Log.d(
                    TAG,
                    "DeepLink data came back null"
                )
                return@DeepLinkListener
            }
            // An example for using is_deferred
            if (deepLinkObj.isDeferred!!) {
                Log.d(
                    TAG,
                    "This is a deferred deep link"
                )
                if (deferred_deep_link_processed_flag == true) {
                    Log.d(
                        TAG,
                        "Deferred deep link was already processed by GCD. This iteration can be skipped."
                    )
                    deferred_deep_link_processed_flag = false
                    return@DeepLinkListener
                }
            } else {
                Log.d(
                    TAG,
                    "This is a direct deep link"
                )
            }
            // An example for getting deep_link_value
            var fruitName: String? = ""
            try {
                fruitName = deepLinkObj.deepLinkValue
                var referrerId: String? = ""
                val dlData = deepLinkObj.clickEvent

                // ** Next if statement is optional **
                // Our sample app's user-invite carries the referrerID in deep_link_sub2
                // See the user-invite section in FruitActivity.java
                if (dlData.has("deep_link_sub2")) {
                    referrerId = deepLinkObj.getStringValue("deep_link_sub2")
                    Log.d(
                        TAG,
                        "The referrerID is: $referrerId"
                    )
                } else {
                    Log.d(
                        TAG,
                        "deep_link_sub2/Referrer ID not found"
                    )
                }
                if (fruitName == null || fruitName == "") {
                    Log.d(
                        TAG,
                        "deep_link_value returned null"
                    )
                    fruitName = deepLinkObj.getStringValue("fruit_name")
                    if (fruitName == null || fruitName == "") {
                        Log.d(
                            TAG,
                            "could not find fruit name"
                        )
                        return@DeepLinkListener
                    }
                    Log.d(
                        TAG,
                        "fruit_name is $fruitName. This is an old link"
                    )
                }
                Log.d(
                    TAG,
                    "The DeepLink will route to: $fruitName"
                )
                // This marks to GCD that UDL already processed this deep link.
                // It is marked to both DL and DDL, but GCD is relevant only for DDL
                deferred_deep_link_processed_flag = true
            } catch (e: Exception) {
                Log.d(
                    TAG,
                    "There's been an error: $e"
                )
                return@DeepLinkListener
            }
        })

//        val conversionListener: AppsFlyerConversionListener = object : AppsFlyerConversionListener {
//            override fun onConversionDataSuccess(conversionDataMap: MutableMap<String, Any>) {
//                for (attrName in conversionDataMap.keys) Log.d(
//                    TAG,
//                    "Conversion attribute: " + attrName + " = " + conversionDataMap[attrName]
//                )
//                val status = Objects.requireNonNull(conversionDataMap["af_status"]).toString()
//                if (status == "Non-organic") {
//                    if (Objects.requireNonNull<Any?>(conversionDataMap["is_first_launch"])
//                            .toString() == "true"
//                    ) {
//                        Log.d(
//                            TAG,
//                            "Conversion: First Launch"
//                        )
//                        //Deferred deep link in case of a legacy link
//                        if (deferred_deep_link_processed_flag == true) {
//                            Log.d(
//                                TAG,
//                                "Deferred deep link was already processed by UDL. The DDL processing in GCD can be skipped."
//                            )
//                            deferred_deep_link_processed_flag = false
//                        } else {
//                            deferred_deep_link_processed_flag = true
//                            if (conversionDataMap.containsKey("fruit_name")) {
//                                conversionDataMap["deep_link_value"] =
//                                    conversionDataMap["fruit_name"]!!
//                            }
//                            val fruitNameStr = conversionDataMap["deep_link_value"] as String?
//                            Log.d(TAG, "onConversionDataSuccess: $fruitNameStr")
//
//                        }
//                    } else {
//                        Log.d(
//                            TAG,
//                            "Conversion: Not First Launch"
//                        )
//                    }
//                } else {
//                    Log.d(
//                        TAG,
//                        "Conversion: This is an organic install."
//                    )
//                }
//            }
//
//            override fun onConversionDataFail(errorMessage: String) {
//                Log.d(
//                    TAG,
//                    "error getting conversion data: $errorMessage"
//                )
//            }
//
//            override fun onAppOpenAttribution(attributionData: Map<String, String>) {
//                Log.d(
//                    TAG,
//                    "onAppOpenAttribution: This is fake call."
//                )
//            }
//
//            override fun onAttributionFailure(errorMessage: String) {
//                Log.d(
//                    TAG,
//                    "error onAttributionFailure : $errorMessage"
//                )
//            }
//        }
        appsflyer.init(APPS_FLYER_API, null, this)
        appsflyer.start(this)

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
        const val APPS_FLYER_API = "sZVF57RuvPVuSyjhpY5TmE"
    }
}