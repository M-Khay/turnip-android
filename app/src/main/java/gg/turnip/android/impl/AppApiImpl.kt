package gg.turnip.android.impl

import android.app.Activity
import android.content.Intent
import androidx.core.content.ContextCompat.startActivity
import gg.turnip.android.AppApi
import gg.turnip.android.ui.onBoarding.UserOnBoardingActivity

import gg.turnip.android.ui.splashscreen.SplashScreenActivity

class AppApiImpl : AppApi {
    override fun onLoginStateChanged(context: Activity) {
        startActivity(context, Intent(context, SplashScreenActivity::class.java),null)
        context.finish()
    }
}