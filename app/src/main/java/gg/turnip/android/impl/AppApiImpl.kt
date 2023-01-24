package gg.turnip.android.impl

import android.app.Activity
import android.content.Intent
import androidx.core.content.ContextCompat.startActivity
import gg.turnip.android.AppApi
import gg.turnip.android.ui.onBoarding.UserOnBoardingActivity

class AppApiImpl : AppApi {
    override fun onLoginStateChanged(context: Activity) {
        startActivity(context, Intent(context, UserOnBoardingActivity.newInstance(false)::class.java),null)
        context.finish()
    }
}