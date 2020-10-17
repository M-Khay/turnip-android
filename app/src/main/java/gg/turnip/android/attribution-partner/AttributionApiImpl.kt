package gg.turnip.android.`attribution-partner`

import android.app.Activity
import android.content.Context
import android.net.Uri
import com.google.android.gms.tasks.OnSuccessListener
import com.google.firebase.dynamiclinks.FirebaseDynamicLinks
import com.google.firebase.dynamiclinks.PendingDynamicLinkData
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Constants.DEEP_LINK
import gg.turnip.streamer.utils.Constants.INSALL_ATTRIBUTE
import gg.turnip.streamer.utils.Constants.PROVIDER
import gg.turnip.streamer.utils.Constants.UTM_CAMPAIGN
import gg.turnip.streamer.utils.Constants.UTM_MEDIUM
import gg.turnip.streamer.utils.Constants.UTM_SOURCE
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.Prefs


class AttributionApiImpl : AttributionApi {

    companion object {
        var appContext: Context? = null
    }

    override fun initialize(appContext: Context) {
        // only pass application context here.
        AttributionApiImpl.appContext = appContext
    }

    override fun startSession(activity: Activity) {
        FirebaseDynamicLinks.getInstance()
            .getDynamicLink(activity.intent)
            .addOnSuccessListener(
                activity, dynamicLinkSuccessListener
            )
            .addOnFailureListener(activity) { e ->
                Log.w("Firebase", "getDynamicLink:onFailure", e)
            }

    }

    private val dynamicLinkSuccessListener =
        OnSuccessListener<PendingDynamicLinkData> { pendingDynamicLinkData ->
            if (appContext == null) {
                throw RuntimeException(
                    "You must initialize AttributionApiImpl first before calling startSession()," +
                            " Please call AttributionApiImpl().initialize() in the Application class onCreate."
                )
            }
            var deepLink: Uri? = null
            // Get deep link from result (may be null if no link is found), such as in case of organic install.
            if (pendingDynamicLinkData != null) {
                deepLink = pendingDynamicLinkData.link
                if (Prefs.getBoolean(Constants.IS_FIRST_TIME_USER)) {
                    AnalyticsApiImpl.trackInstallAttribute(
                        appContext!!,
                        INSALL_ATTRIBUTE,
                        deepLink?.getQueryParameter(UTM_CAMPAIGN) ?: "",
                        deepLink?.getQueryParameter(UTM_SOURCE) ?: "",
                        deepLink?.getQueryParameter(UTM_MEDIUM) ?: "",
                        mutableListOf(
                            Property(DEEP_LINK, deepLink.toString()),
                            Property(PROVIDER, "firebase")
                        )
                    )
                }
            }
        }
}