package gg.turnip.android.ui.splashscreen

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.WindowManager
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import gg.turnip.android.R
import gg.turnip.android.`attribution-partner`.AttributionApi
import gg.turnip.android.network.data.onboarding.OnboardingVersionResponse
import gg.turnip.android.network.data.onboarding.OnboardingVersions
import gg.turnip.android.ui.home.HomeActivity
import gg.turnip.android.ui.onBoarding.FeatureOnBoardingActivity
import gg.turnip.android.ui.onBoarding.UserOnBoardingActivity
import gg.turnip.android.util.OnboardingUtils
import gg.turnip.auth.util.UserUtil
import gg.turnip.auth.util.UserUtil.USER_DAFULT_COUNTRY_PHONE_CODE
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import io.branch.referral.Branch
import io.michaelrocks.libphonenumber.android.PhoneNumberUtil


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
        TurnipPlatformApiImpl.getApp().getAPI(AttributionApi::class.java)?.getBranchDeepLink(
            this,
            branchDeepLinkListener,
            intent
        )

        wireObserver()
    }

    private fun wireObserver() {
        viewModel.onboardingVersionResponse.observe(this) {
            when (it) {
                is Success<OnboardingVersionResponse> -> {
                    val phoneNumberUtil = PhoneNumberUtil.createInstance(this)
                    UserUtil.saveUserCountryNameCode(it.data.data.geo.countryCode)
                    val countryPhoneCode =
                        phoneNumberUtil?.getCountryCodeForRegion(it.data.data.geo.countryCode)
                    UserUtil.saveUserCountryPhoneCode(countryPhoneCode?:USER_DAFULT_COUNTRY_PHONE_CODE)

                    if (it.data.data.features.onBoardingVersion == OnboardingVersions.V1.value) {
                        if (OnboardingUtils.getHasUserOnboarded()) {
                            goToHome()
                        } else {
                            goToUserOnBoarding()
                        }
                    } else {
                        goToHome()
                    }
                }
                is Loading -> {
                }
                else -> {
                    if (OnboardingUtils.getHasUserOnboarded())
                        goToHome()
                    else goToUserOnBoarding()
                }
            }
        }
    }

    private val branchDeepLinkListener =
        Branch.BranchReferralInitListener { _, _ ->
            if (OnboardingUtils.getHasUserOnboarded()) {
                goToHome()
            } else {
                viewModel.getOnboardingVersionForUser(this)
            }
        }

    private fun goToHome() {
        startActivity(HomeActivity.getIntent(this))
        finish()
    }

    private fun goToOnBoarding() {
        startActivity(Intent(this, FeatureOnBoardingActivity::class.java))
        finish()
    }

    private fun goToUserOnBoarding() {
        startActivity(UserOnBoardingActivity.getIntent(this, false))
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
