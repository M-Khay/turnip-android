package gg.turnip.android.ui.splashscreen

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.WindowManager
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.appsflyer.AppsFlyerLib
import com.appsflyer.deeplink.DeepLinkListener
import com.appsflyer.deeplink.DeepLinkResult
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.util.Constants.REFERRER_USER
import gg.turnip.android.R
import gg.turnip.android.application.TurnipApplication
import gg.turnip.android.network.data.onboarding.OnboardingVersionResponse
import gg.turnip.android.network.data.onboarding.OnboardingVersions
import gg.turnip.android.ui.home.HomeActivity
import gg.turnip.android.ui.home.HomeViewModel
import gg.turnip.android.ui.onBoarding.UserOnBoardingActivity
import gg.turnip.android.util.ApiConstant
import gg.turnip.android.util.OnboardingUtils
import gg.turnip.android.util.Util
import gg.turnip.auth.util.Prefs
import gg.turnip.auth.util.UserUtil
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success


class SplashScreenActivity : AppCompatActivity() {

    val viewModel: SplashScreenViewModel by viewModels()
    val homeViewModel: HomeViewModel by viewModels()

    val startTIme = System.currentTimeMillis()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        )
        setContentView(R.layout.activity_splash_screen)

        initAppsFlyerListener()
        wireObserver()

        val isOnboardingDone = OnboardingUtils.getHasUserOnboarded()
        val isAdditionalOnboardingCompleted = OnboardingUtils.isOnboardingStepPending(this, homeViewModel).not()
        if( true || isOnboardingDone && isAdditionalOnboardingCompleted){
            goToHome()
        } else if (isOnboardingDone) {
            goToAdditionalOnboarding()
        } else {
            ZapEventTrackerHelper(this).trackApiRequest(getPageType(),url = ApiConstant.PRE_BOARD)
            viewModel.getOnboardingVersionForUser(this)
        }
    }

    override fun onResume() {
        super.onResume()
        logPageViewEvent()
    }

    override fun onPause() {
        super.onPause()
        ZapEventTrackerHelper(this).trackPageViewDuration("view_splash_screen_page",startTIme,null,null)
    }

    fun getPageType() = "splash_screen_page"

    private fun logPageViewEvent() {
        ZapEventTrackerHelper(this).trackPageViewEvent(getPageType())
    }

    private fun goToAdditionalOnboarding() {
        val newIntent = Intent(this, UserOnBoardingActivity.newInstance(false,null, onboardingStageValue = OnboardingUtils.OnboardingStage.ADD_INSTITUTION)::class.java)
        newIntent.data = intent.data
        startActivity(newIntent)
        finish()
    }

    private fun wireObserver() {
        viewModel.onboardingVersionResponse.observe(this) {
            when (it) {
                is Success<OnboardingVersionResponse> -> {
                    UserUtil.saveUserCountryNameCode(it.data.data.geo.countryCode)
                    val isOnboardingDone = OnboardingUtils.getHasUserOnboarded()
                    val isAdditionalOnboardingCompleted = OnboardingUtils.isOnboardingStepPending(
                        this,
                        homeViewModel
                    ).not()
                    
                    if (it.data.data.features.onBoardingVersion == OnboardingVersions.V1.value) {
                        if (isOnboardingDone && isAdditionalOnboardingCompleted) {
                            goToHome()
                        } else if ( isOnboardingDone) {
                            goToAdditionalOnboarding()
                        }else{
                            goToUserOnBoarding(it.data.data.geo.countryCode)
                        }
                    } else {
                        goToHome()
                    }
                }
                is Loading->{

                }
                else -> {
                    if (OnboardingUtils.getHasUserOnboarded())
                        goToHome()
                    else goToUserOnBoarding(null)
                }
            }
        }
    }


    private fun initAppsFlyerListener() {
        AppsFlyerLib.getInstance().subscribeForDeepLink(DeepLinkListener { deepLinkResult ->
            val dlStatus = deepLinkResult.status
            if (dlStatus == DeepLinkResult.Status.FOUND) {
                onNewDeeplinkFound(deepLinkResult)
            } else if (dlStatus == DeepLinkResult.Status.NOT_FOUND) {
                Log.d(TurnipApplication.TAG, "Deep link not found")
                return@DeepLinkListener
            } else {
                // dlStatus == DeepLinkResult.Status.ERROR
                val dlError = deepLinkResult.error
                Log.d(
                    TurnipApplication.TAG,
                    "There was an error getting Deep Link data: $dlError"
                )
                return@DeepLinkListener
            }
        })
    }

    private fun onNewDeeplinkFound(deepLinkResult: DeepLinkResult) {
        Util.getDeepLinkValue(deepLinkResult)?.let { link ->
            if (deepLinkResult.deepLink.getStringValue("is_deferred") == "true") {
                Prefs.putString(REFERRER_USER, link)
            } else {
                Util.openLink = link
            }
        }
    }

    private fun goToHome() {
            val newIntent = HomeActivity.getIntent(this)
            newIntent.data = intent.data
            startActivity(newIntent)
            finish()
    }

    private fun goToUserOnBoarding(countryCode: String?) {
        val newIntent = Intent(this, UserOnBoardingActivity.newInstance(false,countryCode?:"in")::class.java)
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
