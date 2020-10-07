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
import gg.turnip.streamer.utils.Constants.CAMPAIGN
import gg.turnip.streamer.utils.Constants.DEEP_LINK
import gg.turnip.streamer.utils.Constants.INSALL_ATTRIBUTE
import gg.turnip.streamer.utils.Constants.MEDIUM
import gg.turnip.streamer.utils.Constants.PROVIDER
import gg.turnip.streamer.utils.Constants.UTM_CAMPAIGN
import gg.turnip.streamer.utils.Constants.UTM_MEDIUM
import gg.turnip.streamer.utils.Constants.UTM_SOURCE
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.Prefs
import io.branch.referral.Branch
import io.branch.referral.BranchError
import org.json.JSONObject


class AttributionApiImpl : AttributionApi {
    val IS_FIRST_SESSION = "is_first_session"
    val CLICKED_BRANCH_LINK = "clicked_branch_link"

    companion object {
        var appContext: Context? = null
    }

    override fun initialize(appContext: Context) {
        // only pass application context here.
        AttributionApiImpl.appContext = appContext
        Branch.getAutoInstance(appContext);
        //Firebase doesn't need any initialization
    }

    override fun startSession(activity: Activity) {
        Branch.sessionBuilder(activity).withCallback(branchReferrelListener)
            .withData(activity.intent?.data).init()
        pushInstallReferralEvents(activity)

        FirebaseDynamicLinks.getInstance()
            .getDynamicLink(activity.intent)
            .addOnSuccessListener(
                activity, dynamicLinkSuccessListener
            )
            .addOnFailureListener(activity) { e ->
                Log.w("Firebase", "getDynamicLink:onFailure", e)
            }

    }

    // Branch re-init (in case Activity is already in foreground when Branch link is clicked)
    override fun restartSession(activity: Activity) {
        Branch.sessionBuilder(activity).withCallback(branchReferrelListener).reInit()
    }

    /**
    Do not call this method before calling {@link BranchApiImpl#initialize()}
     */
    override fun getInstance(context: Context): Branch {
        return Branch.getInstance(context)
    }

    override fun pushInstallReferralEvents(context: Context) {
        if (appContext == null) {
            throw RuntimeException(
                "You must initialize Branch first before accessing pushInstallReferralEvents()," +
                        " Please call BranchApiImpl().initialize() in the Application class onCreate."
            )
        }
        val branch = Branch.getInstance()
        branch.firstReferringParams.let {
            if (it.length() > 0) {
                if (it.get(IS_FIRST_SESSION) == true && it.get(CLICKED_BRANCH_LINK) == true) {
                    AnalyticsApiImpl.track(
                        context,
                        "Install Attributed"
                        ,
                        mutableListOf(
                            Property(
                                Constants.SOURCE,
                                if (it.has(CAMPAIGN)) it.getString(CAMPAIGN) else ""
                            ),
                            Property(
                                MEDIUM,
                                if (it.has(MEDIUM)) it.getString(MEDIUM) else ""
                            )
                        )
                    )
                }
            }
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

    object branchReferrelListener : Branch.BranchReferralInitListener {
        override fun onInitFinished(referringParams: JSONObject?, error: BranchError?) {
            //TODO, consume referringParams as needed in future.
        }
    }

}