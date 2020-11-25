package gg.turnip.android.`attribution-partner`

import android.app.Activity
import android.content.Context
import android.net.Uri
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.firebase.dynamiclinks.FirebaseDynamicLinks
import com.google.firebase.dynamiclinks.PendingDynamicLinkData
import gg.turnip.android.util.Constants
import gg.turnip.streamer.utils.Log


class AttributionApiImpl : AttributionApi {

    companion object {
        var appContext: Context? = null
    }

    override fun initialize(appContext: Context) {
        // only pass application context here.
        AttributionApiImpl.appContext = appContext
    }

    override fun getFirebaseDynamicLink(activity: Activity, dynamicLinkCallback: OnSuccessListener<PendingDynamicLinkData>, failureListener: OnFailureListener) {
        FirebaseDynamicLinks.getInstance()
            .getDynamicLink(activity.intent)
            .addOnSuccessListener(
                activity){ pendingDynamicLinkData ->
                    if (AttributionApiImpl.appContext == null) {
                        throw RuntimeException(
                            "You must initialize AttributionApiImpl first before calling startSession()," +
                                    " Please call AttributionApiImpl().initialize() in the Application class onCreate."
                        )
                    }
                    dynamicLinkCallback.onSuccess(pendingDynamicLinkData)
                    // Get deep link from result (may be null if no link is found), such as in case of organic install.
//                    if (pendingDynamicLinkData != null) {
//                        deepLink = pendingDynamicLinkData.link
//                        if(deepLink.toString().contains(Constants.ROOM_DEEP_LINK_HOST)){
//                            dynamicLinkSuccessListener[0].onSuccess(pendingDynamicLinkData)
//                        }else if(deepLink.toString().contains(Constants.ATTRIBUTION_DEEP_LINK_HOST)) {
//                            dynamicLinkSuccessListener[1].onSuccess(pendingDynamicLinkData)
//                        }

                    }

            .addOnFailureListener(activity) { e ->
                failureListener.onFailure(e)
                Log.w("Firebase", "getDynamicLink:onFailure", e)
            }

    }


}