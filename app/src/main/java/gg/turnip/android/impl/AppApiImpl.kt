package gg.turnip.android.impl

import android.app.Activity
import android.content.Intent
import androidx.core.content.ContextCompat.startActivity
import com.rooms.impl.TurnipRoomAPI
import gg.turnip.android.AppApi
import gg.turnip.android.application.TurnipApplication
import gg.turnip.android.ui.home.HomeActivity
import gg.turnip.android.ui.home.HomeActivityAdapter

import gg.turnip.android.ui.splashscreen.SplashScreenActivity
import gg.turnip.api.StreamerApi
import gg.turnip.platform.TurnipPlatformApiImpl

class AppApiImpl : AppApi {
    override fun onUserLogoutSuccess(context: Activity) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRoomAPI::class.java)?.onUserLogout()
        TurnipPlatformApiImpl.getApp().getAPI(StreamerApi::class.java)?.onUserLogout()
        startActivity(context, Intent(context, SplashScreenActivity::class.java),null)
        context.finish()
    }

    override fun shouldOverrideSelectedTabTo(position: Int) {
        HomeActivity.overrideSelectedTabPosition = HomeActivityAdapter.TabName.getTabNameForPosition(position)
    }
}