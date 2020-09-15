package gg.turnip.android.branch

import android.app.Activity
import android.content.Context
import gg.turnip.streamer.utils.Log
import io.branch.referral.Branch
import io.branch.referral.BranchError
import org.json.JSONObject

class BranchApiImpl : BranchApi {

    companion object {
        var appContext: Context? = null
    }

    override fun initialize(appContext: Context) {
        // only pass application context here.
        BranchApiImpl.appContext = appContext
        Branch.getAutoInstance(appContext);
    }

    override fun startSession(activity: Activity) {
        Branch.sessionBuilder(activity).withCallback(branchReferrelListener)
            .withData(activity.intent?.data).init()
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

    override fun pushInstallReferralEvents() {
        if (appContext == null) {
            throw RuntimeException(
                "You must initialize Branch first before accessing pushInstallReferralEvents()," +
                        " Please call BranchApiImpl().initialize() in the Application class onCreate."
            )
        }
        val branch = Branch.getInstance()
        val installParams: JSONObject = branch.firstReferringParams
    }


    object branchReferrelListener : Branch.BranchReferralInitListener {
        override fun onInitFinished(referringParams: JSONObject?, error: BranchError?) {
            //TODO, consume referringParams as needed in future.
        }
    }

}