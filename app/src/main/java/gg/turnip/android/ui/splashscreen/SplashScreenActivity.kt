package gg.turnip.android.ui.splashscreen

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.WindowManager
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import gg.turnip.android.R
import gg.turnip.android.attributionpartner.AttributionApi
import gg.turnip.android.network.data.onboarding.OnboardingVersionResponse
import gg.turnip.android.network.data.onboarding.OnboardingVersions
import gg.turnip.android.ui.home.HomeActivity
import gg.turnip.android.ui.onBoarding.FeatureOnBoardingActivity
import gg.turnip.android.ui.onBoarding.UserOnBoardingActivity
import gg.turnip.android.util.OnboardingUtils
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success


class SplashScreenActivity : AppCompatActivity() {
    val viewModel: SplashScreenViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        )
        setContentView(R.layout.activity_splash_screen)

        // After branch has retrieved its deeplink, we go to next activity.
//        TurnipPlatformApiImpl.getApp().getAPI(AttributionApi::class.java)?.getBranchDeepLink(
//            this,
//            branchDeepLinkListener,
//            intent
//        )

        wireObserver()

        if(OnboardingUtils.getHasUserOnboarded()){
            goToHome()
        }else {
            viewModel.getOnboardingVersionForUser(this)
        }

    }

    private fun wireObserver() {
        viewModel.onboardingVersionResponse.observe(this) {
            when (it) {
                is Success<OnboardingVersionResponse> -> {
                    if (it.data.data.features.onBoardingVersion == OnboardingVersions.V1.value) {
                        if (OnboardingUtils.getHasUserOnboarded()) {
                            goToHome()
                        }else{ goToUserOnBoarding() }
                    } else {
                        goToHome()
                    }
                }
                is Loading->{

                }
                else -> {
                    if (OnboardingUtils.getHasUserOnboarded())
                        goToHome()
                    else goToUserOnBoarding()
                }
            }
        }
    }

//    private val branchDeepLinkListener =
//        Branch.BranchReferralInitListener { _, _ ->
//            if(OnboardingUtils.getHasUserOnboarded()){
//                goToHome()
//            }else {
//                viewModel.getOnboardingVersionForUser(this)
//            }
//
//        }


    private fun goToHome() {
        val newIntent = HomeActivity.getIntent(this)
        newIntent.data = intent.data
        startActivity(newIntent)
        finish()
    }

    private fun goToUserOnBoarding() {
        val newIntent = Intent(this, UserOnBoardingActivity.newInstance(false)::class.java)
        newIntent.data = intent.data
        startActivity(newIntent)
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
        setIntent(intent)
        super.onNewIntent(intent)
    }

}
