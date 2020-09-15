package gg.turnip.android.branch

import android.app.Activity
import android.content.Context
import io.branch.referral.Branch

interface BranchApi {

    fun initialize(context : Context)

    fun startSession(activity : Activity)

    fun restartSession(activity : Activity)

    fun getInstance(context: Context): Branch

    fun pushInstallReferralEvents(context: Context)
}

