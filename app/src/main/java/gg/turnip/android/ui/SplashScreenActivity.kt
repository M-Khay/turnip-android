package gg.turnip.android.ui

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import gg.turnip.android.R
import gg.turnip.android.`attribution-partner`.AttributionApi
import gg.turnip.android.ui.home.HomeActivity
import gg.turnip.android.ui.onBoarding.FeatureOnBoardingActivity
import gg.turnip.android.ui.onBoarding.UserOnBoardingActivity
import gg.turnip.android.util.OnboardingUtils
import gg.turnip.platform.TurnipPlatformApiImpl
import io.branch.referral.Branch


class SplashScreenActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        )
        setContentView(R.layout.activity_splash_screen)

        // After branch has retrieved its deeplink, we go to next activity.
        TurnipPlatformApiImpl.getApp().getAPI(AttributionApi::class.java)?.getBranchDeepLink(
            this,
            branchDeepLinkListener,
            intent
        )
    }

    private val branchDeepLinkListener =
        Branch.BranchReferralInitListener { _, _ ->
             if (OnboardingUtils.getHasUserOnboarded())
                 goToHome()
             else goToUserOnBoarding()
        }


    private fun goToHome() {
        startActivity(Intent(this, HomeActivity::class.java))
        finish()
    }

    private fun goToOnBoarding() {
        startActivity(Intent(this, FeatureOnBoardingActivity::class.java))
        finish()
    }

    private fun goToUserOnBoarding() {
        startActivity(Intent(this, UserOnBoardingActivity.newInstance(false)::class.java))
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
