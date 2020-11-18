package gg.turnip.android.ui

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.view.Menu
import android.view.MenuItem
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import com.rooms.impl.TurnipRoomAPI
import gg.turnip.android.BuildConfig
import gg.turnip.android.R
import gg.turnip.android.ui.home.HomeActivity
import gg.turnip.android.ui.onBoarding.OnBoardingActivity
import gg.turnip.api.StreamerApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs


class SplashScreenActivity : AppCompatActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        )
        setContentView(R.layout.activity_splash_screen)

        Handler().postDelayed({
//            if (!Prefs.getBoolean(Constants.IS_FIRST_TIME_USER)) goToStartStreaming()
//            else goToOnBoarding()
            gotoMain()
        }, 2000)

    }


    override fun onStart() {
        super.onStart()
        // TODO : remove post testing
        if (BuildConfig.DEBUG && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO),2121)
        }
    }


    private fun goToStartStreaming() {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRoomAPI::class.java)?.launchService(this)
        TurnipPlatformApiImpl.getApp().getAPI<StreamerApi>(StreamerApi::class.java)?.launch(this)
        finish()
    }

    private fun goToOnBoarding() {
        startActivity(Intent(this, OnBoardingActivity::class.java))
        finish()
    }

    private fun gotoMain() {
        startActivity(Intent(this, HomeActivity::class.java))
        finish()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        // Inflate the menu; this adds items to the action bar if it is present.
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        return when (item.itemId) {
            R.id.action_settings -> true
            else -> super.onOptionsItemSelected(item)
        }
    }




}
