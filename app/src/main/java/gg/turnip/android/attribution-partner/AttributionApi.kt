package gg.turnip.android.`attribution-partner`

import android.app.Activity
import android.content.Context
import io.branch.referral.Branch

interface AttributionApi {

    fun initialize(context : Context)

    fun startSession(activity : Activity)

    fun restartSession(activity : Activity)

    fun getInstance(context: Context): Branch

    fun pushInstallReferralEvents(context: Context)
}

