package gg.turnip.android.`attribution-partner`

import android.app.Activity
import android.content.Context
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.firebase.dynamiclinks.PendingDynamicLinkData

interface AttributionApi {

    fun initialize(context: Context)

    fun getFirebaseDynamicLink(
        activity: Activity,
        dynamicLinkSuccessListener: OnSuccessListener<PendingDynamicLinkData>,
        onFailureCallback: OnFailureListener
    )
}

