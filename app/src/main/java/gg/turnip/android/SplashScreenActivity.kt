package gg.turnip.android

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.view.Menu
import android.view.MenuItem
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import gg.turnip.android.onBoarding.OnBoardingActivity
import gg.turnip.api.StreamerApi
import gg.turnip.android.branch.BranchApiImpl
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs
import io.branch.referral.validators.IntegrationValidator


class SplashScreenActivity : AppCompatActivity() {

    val branchApiImpl = BranchApiImpl()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        )
        setContentView(R.layout.activity_main)

        Handler().postDelayed({

            if (!Prefs.getBoolean(Constants.IS_FIRST_TIME_USER)) goToStartStreaming()
            else goToOnBoarding()

        }, 2000)


    }


    override fun onStart() {
        super.onStart()
        branchApiImpl.startSession(SplashScreenActivity@this)
        branchApiImpl.pushInstallReferralEvents(context = SplashScreenActivity@this)
    }


    private fun goToStartStreaming() {
        TurnipPlatformApiImpl.getApp().getAPI<StreamerApi>(StreamerApi::class.java)?.launch(this)
        finish()
    }

    private fun goToOnBoarding() {
        startActivity(Intent(this, OnBoardingActivity::class.java))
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

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        // Branch re-init (in case Activity is already in foreground when Branch link is clicked)
        branchApiImpl.restartSession(this)
    }


}
