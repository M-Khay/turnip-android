package gg.turnip.android.`attribution-partner`

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.firebase.dynamiclinks.FirebaseDynamicLinks
import com.google.firebase.dynamiclinks.PendingDynamicLinkData
import com.rooms.impl.TurnipRoomAPI
import com.rooms.zapApi.TurnipZapApi
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.android.AppApi
import gg.turnip.android.ui.home.HomeActivityAdapter
import gg.turnip.android.util.Constants
import gg.turnip.auth.util.AuthUtils
import gg.turnip.auth.util.UserUtil
import gg.turnip.platform.App
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.Prefs
import io.branch.referral.Branch


class AttributionApiImpl(private val appContext: Context) : AttributionApi {


    override fun getFirebaseDynamicLink(
        activity: Activity,
        dynamicLinkCallback: OnSuccessListener<PendingDynamicLinkData?>,
        failureListener: OnFailureListener
    ) {
        FirebaseDynamicLinks.getInstance()
            .getDynamicLink(activity.intent)
            .addOnSuccessListener(
                activity
            ) { pendingDynamicLinkData ->
                if (pendingDynamicLinkData != null) {
                    val deepLink = pendingDynamicLinkData.link

                    if (deepLink.toString()
                            .contains(Constants.CLUB_DEEP_LINK_HOST)
                        && UserUtil.hasZapFeatureFlagEnabled()
                    ) {
                        App.getAPI(TurnipZapApi::class.java)
                            ?.getFirebaseDynamicLickSuccessListener()?.onSuccess(
                                pendingDynamicLinkData
                            )
                        // since zaps are on first tab,
                        // and if deeplink contains clubs/profile link then first tab should be selected.
                        App.getAPI(AppApi::class.java)
                            ?.shouldOverrideSelectedTabTo(HomeActivityAdapter.TabName.ZAP_FRIEND_FEED.value)
                    } else if ((deepLink.toString()
                            .contains(Constants.ROOM_DEEP_LINK_HOST) || deepLink.toString()
                            .contains(Constants.CLUB_DEEP_LINK_HOST))
                        && UserUtil.hasRoomFeatureFlagEnabled()
                    ) {
                        App.getAPI(TurnipRoomAPI::class.java)
                            ?.getFirebaseDynamicLickSuccessListener()?.onSuccess(
                                pendingDynamicLinkData
                            )
                        // since rooms are on third tab,
                        // and if deeplink contains rooms or clubs link then third tab should be selected.
                        App.getAPI(AppApi::class.java)
                            ?.shouldOverrideSelectedTabTo(HomeActivityAdapter.TabName.ROOM.value)
                    } else if (
                        deepLink.toString().contains(Constants.ATTRIBUTION_DEEP_LINK_HOST)
                    ) {
                        attributionFirebaseDynamicLinkListener.onSuccess(pendingDynamicLinkData)
                    }
                }
                dynamicLinkCallback.onSuccess(pendingDynamicLinkData)
            }

            .addOnFailureListener(activity) { e ->
                failureListener.onFailure(e)
                Log.e("Firebase", "getDynamicLink:onFailure", e)
            }

    }

    override fun getBranchDeepLink(
        activity: Activity,
        branchReferralInitListener: Branch.BranchReferralInitListener,
        intent: Intent
    ) {
//        Branch.enableLogging();
        Branch.sessionBuilder(activity).withCallback { referringParams, error ->
            if (error == null) {
                if (referringParams?.isNull("roomId")?.not() == true) {
                    App.getAPI(TurnipRoomAPI::class.java)
                        ?.getBranchDynamicLickSuccessListener()
                        ?.invoke(false, referringParams.getString("roomId"))
                } else if (referringParams?.isNull("clubId")?.not() == true) {
                    App.getAPI(TurnipRoomAPI::class.java)
                        ?.getBranchDynamicLickSuccessListener()
                        ?.invoke(true, referringParams.getString("clubId"))
                }

            } else {
                Log.e("Branch Error", error.message)
            }

            branchReferralInitListener.onInitFinished(referringParams, error)

        }.withData(intent?.data).init()


    }


    private val attributionFirebaseDynamicLinkListener =
        OnSuccessListener<PendingDynamicLinkData> { pendingDynamicLinkData ->
            val deepLink: Uri?
            // Get deep link from result (may be null if no link is found), such as in case of organic install.
            if (pendingDynamicLinkData != null) {
                deepLink = pendingDynamicLinkData.link
                if (Prefs.getBoolean(gg.turnip.streamer.utils.Constants.IS_FIRST_TIME_USER)) {
                    AnalyticsApiImpl.trackInstallAttribute(
                        appContext,
                        gg.turnip.streamer.utils.Constants.INSALL_ATTRIBUTE,
                        deepLink?.getQueryParameter(gg.turnip.streamer.utils.Constants.UTM_CAMPAIGN)
                            ?: "",
                        deepLink?.getQueryParameter(gg.turnip.streamer.utils.Constants.UTM_SOURCE)
                            ?: "",
                        deepLink?.getQueryParameter(gg.turnip.streamer.utils.Constants.UTM_MEDIUM)
                            ?: "",
                        mutableListOf(
                            Property(
                                gg.turnip.streamer.utils.Constants.DEEP_LINK,
                                deepLink.toString()
                            ),
                            Property(gg.turnip.streamer.utils.Constants.PROVIDER, "firebase")
                        )
                    )
                }
            }
        }

}