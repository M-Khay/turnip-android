package gg.turnip.android.`attribution-partner`

import android.app.Activity
import android.content.Context
import android.content.Intent
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.firebase.dynamiclinks.PendingDynamicLinkData
import io.branch.referral.Branch

interface AttributionApi {

    fun getFirebaseDynamicLink(
        activity: Activity,
        dynamicLinkSuccessListener: OnSuccessListener<PendingDynamicLinkData?>,
        onFailureCallback: OnFailureListener
    )

    fun getBranchDeepLink(
        activity: Activity,
        branchReferralInitListener: Branch.BranchReferralInitListener,
        intent: Intent
    )
}

