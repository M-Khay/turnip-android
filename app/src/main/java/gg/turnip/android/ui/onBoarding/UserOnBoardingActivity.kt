package gg.turnip.android.ui.onBoarding

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Observer
import androidx.navigation.fragment.NavHostFragment
import com.rooms.network.remote.data.MeResponse
import gg.turnip.android.R
import gg.turnip.android.databinding.ActivityUserOnboardingBinding
import gg.turnip.android.ui.BaseLoginActivity
import gg.turnip.android.ui.home.HomeActivity
import gg.turnip.android.ui.onBoarding.dialogbox.NoAccountFoundDialogBox
import gg.turnip.android.util.OnboardingUtils
import gg.turnip.android.util.OnboardingUtils.OnboardingStage.ADD_BIRTHDATE
import gg.turnip.android.util.OnboardingUtils.OnboardingStage.ENTER_PHONE_NUMBER
import gg.turnip.auth.util.AuthUtils
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.LiveEvent
import gg.turnip.streamer.utils.Log


private val DEFAULT_COUNTRY_CODE = "in"

class UserOnBoardingActivity : BaseLoginActivity() {

    lateinit var mBinding : ActivityUserOnboardingBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("Mukesh", "onCreate: UserOnBoardingActivity")

        mBinding = DataBindingUtil.setContentView(this, R.layout.activity_user_onboarding)
        setContentView(mBinding.root)
        val navHost =
            supportFragmentManager.findFragmentById(R.id.onboarding_nav_host_container) as NavHostFragment
        val navController = navHost.navController
        val navInflater = navController.navInflater
        val bundle = Bundle()
        bundle.putBoolean(PhoneNumberSignupFragment.isLogginIn, isLoggingIn)
        bundle.putString(PhoneNumberSignupFragment.profilePictureUrl, profilePicUrl)
        bundle.putString(PhoneNumberSignupFragment.userCountryCodeName, userCountryCodeName ?: DEFAULT_COUNTRY_CODE)
        bundle.putString(PhoneNumberSignupFragment.userName, userName)
        if (AuthUtils.isUserTokenPresent()) {
            bundle.putBoolean(PhoneNumberSignupFragment.isLogginIn, true)
        }
        val navGraph = navInflater.inflate(R.navigation.onboarding_container_nav_graph)


        when (onboardingStage) {
            ADD_BIRTHDATE -> {
                navGraph.setStartDestination(R.id.addBirthdayFragment)
            }
            else -> {
                navGraph.setStartDestination(R.id.phoneNumberSignupFragment)
            }
        }
        navController.setGraph(navGraph, bundle)
        startIntroVideoDownload()

    }

    private fun wireObserver() {
        viewModel.meResponse.observe(this, Observer {
            if (it != null) {
                onMeDataReceived(it)
            }
        })
    }

    override fun onStart() {
        super.onStart()
    }

    override fun onResume() {
        super.onResume()
        wireObserver()
    }

    private fun onMeDataReceived(it: StatefulResult<LiveEvent<MeResponse>>) {

        when (it) {
            is Success<LiveEvent<MeResponse>> -> {
                val meData = it.data.getContentIfNotHandled()
                meData?.let {
                    saveMeResponse(meData)
                    OnboardingUtils.saveUserOnboardedState(true)
                    goToHome()
                }

                mBinding.onboardingProgressBar.visibility = View.GONE

            }
            is Loading -> {
                mBinding.onboardingProgressBar.visibility = View.VISIBLE
            }
            is Failed -> {
                viewModel._meResponse.value = null
                mBinding.onboardingProgressBar.visibility = View.GONE
                NoAccountFoundDialogBox(this).showDialog(
                    object : NoAccountFoundDialogBox.NoAccountFoundPositiveButtonListener {
                        override fun onOkayButtonClicked() {
                        }
                    })
                Log.d("loginfailed", it.apiErrorMessage.toString())
            }
            else -> {
                mBinding.onboardingProgressBar.visibility = View.GONE
            }
        }
    }

    private fun goToHome() {
        val newIntent = HomeActivity.getIntent(this)
        newIntent.data = intent.data
        newIntent.putExtra(Constants.ACTION, intent.getStringExtra(Constants.ACTION))
        newIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(newIntent)
        finish()
    }

    companion object {
        val IS_LOGGING_IN = "is_logging_in"
        var isLoggingIn: Boolean = false
        var userCountryCodeName: String? = DEFAULT_COUNTRY_CODE
        var profilePicUrl: String? = ""
        var userName: String? = ""
        var onboardingStage: OnboardingUtils.OnboardingStage = ENTER_PHONE_NUMBER


        @JvmStatic
        fun newInstance(
            isLoggingInValue: Boolean = false,
            userCountryCodeNameValue:String? = DEFAULT_COUNTRY_CODE,
            profilePicUrlValue: String? = "",
            userHandleValue: String? = "",
            onboardingStageValue: OnboardingUtils.OnboardingStage = ENTER_PHONE_NUMBER
        ): UserOnBoardingActivity {
            return UserOnBoardingActivity().apply {
                isLoggingIn = isLoggingInValue
                profilePicUrl = profilePicUrlValue
                userName = userHandleValue
                onboardingStage = onboardingStageValue
                userCountryCodeName= userCountryCodeNameValue
            }
        }

        @JvmStatic
        fun getIntent(
            activity: Activity,
            isLoggingInValue: Boolean = false,
            profilePicUrlValue: String? = "",
            userHandleValue: String? = ""
        ): Intent {
            val userOnboardingItent =
                Intent(activity, UserOnBoardingActivity.newInstance(false)::class.java)
            userOnboardingItent.data = activity.intent.data
            return userOnboardingItent
        }
    }
}
