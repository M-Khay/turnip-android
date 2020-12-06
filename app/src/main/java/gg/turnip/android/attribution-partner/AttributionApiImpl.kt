package gg.turnip.android.`attribution-partner`

import android.app.Activity
import android.content.Context
import android.net.Uri
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.firebase.dynamiclinks.FirebaseDynamicLinks
import com.google.firebase.dynamiclinks.PendingDynamicLinkData
import com.rooms.impl.TurnipRoomAPI
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.android.util.Constants
import gg.turnip.platform.App
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.Prefs


class AttributionApiImpl(private val appContext: Context) : AttributionApi {

    companion object {
        var appContext: Context? = null
    }

    override fun getFirebaseDynamicLink(
        activity: Activity,
        dynamicLinkCallback: OnSuccessListener<PendingDynamicLinkData>,
        failureListener: OnFailureListener
    ) {
        FirebaseDynamicLinks.getInstance()
            .getDynamicLink(activity.intent)
            .addOnSuccessListener(
                activity
            ) { pendingDynamicLinkData ->
                if (appContext == null) {
                    throw RuntimeException(
                        "You must initialize AttributionApiImpl first before calling startSession()," +
                                " Please call AttributionApiImpl().initialize() in the Application class onCreate."
                    )
                }
                dynamicLinkCallback.onSuccess(pendingDynamicLinkData)
                if (pendingDynamicLinkData != null) {
                    val deepLink = pendingDynamicLinkData.link
                    if (deepLink.toString()
                            .contains(Constants.ROOM_DEEP_LINK_HOST)
                    ) {
                        App.getAPI(TurnipRoomAPI::class.java)?.getFirebaseDynamicLickSuccessListener()?.onSuccess(
                            pendingDynamicLinkData
                        )
                    } else if (deepLink.toString()
                            .contains(Constants.ATTRIBUTION_DEEP_LINK_HOST)
                    ) {

                        attributionFirebaseDynamicLinkListener.onSuccess(pendingDynamicLinkData)
                    }
                }
            }

            .addOnFailureListener(activity) { e ->
                failureListener.onFailure(e)
                Log.w("Firebase", "getDynamicLink:onFailure", e)
            }

    }


    private val attributionFirebaseDynamicLinkListener =
        OnSuccessListener<PendingDynamicLinkData> { pendingDynamicLinkData ->
            if (AttributionApiImpl.appContext == null) {
                throw RuntimeException(
                    "You must initialize AttributionApiImpl first before calling startSession()," +
                            " Please call AttributionApiImpl().initialize() in the Application class onCreate."
                )
            }
            var deepLink: Uri? = null
            // Get deep link from result (may be null if no link is found), such as in case of organic install.
            if (pendingDynamicLinkData != null) {
                deepLink = pendingDynamicLinkData.link
                if (Prefs.getBoolean(gg.turnip.streamer.utils.Constants.IS_FIRST_TIME_USER)) {
                    AnalyticsApiImpl.trackInstallAttribute(
                        AttributionApiImpl.appContext!!,
                        gg.turnip.streamer.utils.Constants.INSALL_ATTRIBUTE,
                        deepLink?.getQueryParameter(gg.turnip.streamer.utils.Constants.UTM_CAMPAIGN) ?: "",
                        deepLink?.getQueryParameter(gg.turnip.streamer.utils.Constants.UTM_SOURCE) ?: "",
                        deepLink?.getQueryParameter(gg.turnip.streamer.utils.Constants.UTM_MEDIUM) ?: "",
                        mutableListOf(
                            Property(gg.turnip.streamer.utils.Constants.DEEP_LINK, deepLink.toString()),
                            Property(gg.turnip.streamer.utils.Constants.PROVIDER, "firebase")
                        )
                    )
                }
            }
        }

}