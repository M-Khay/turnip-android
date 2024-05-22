package gg.turnip.android.ui.onBoarding

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import androidx.lifecycle.Observer
import androidx.navigation.fragment.NavHostFragment
import androidx.work.WorkManager
import com.appsflyer.AFInAppEventType
import com.appsflyer.AppsFlyerLib
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.network.remote.data.MeResponse
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.android.ContactSyncWorker
import gg.turnip.android.R
import gg.turnip.android.databinding.ActivityUserOnboardingBinding
import gg.turnip.android.ui.BaseLoginActivity
import gg.turnip.android.ui.home.HomeActivity
import gg.turnip.android.ui.onBoarding.add_bestie.AddBestiesFragment
import gg.turnip.android.ui.onBoarding.contact_sync.SyncContactListFragment
import gg.turnip.android.ui.onBoarding.dialogbox.MandatorySyncContactsFragment
import gg.turnip.android.ui.onBoarding.dialogbox.NoAccountFoundDialogBox
import gg.turnip.android.ui.onBoarding.followrecommendation.FollowUserRecommendationFragment
import gg.turnip.android.util.OnboardingUtils
import gg.turnip.android.util.OnboardingUtils.OnboardingStage.ENTER_PHONE_NUMBER
import gg.turnip.android.util.Util
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.auth.util.AuthUtils
import gg.turnip.auth.util.UserUtil
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.LiveEvent
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.PermissionHelper


private val DEFAULT_COUNTRY_CODE = "in"


class UserOnBoardingActivity :
    SyncContactListFragment.SyncContactFragmentListListener,
    FollowUserRecommendationFragment.FollowUserRecommendationFragmentListener,
    AddBestiesFragment.AddBestieFragmentListener,
    PNPermissionFragment.PNPermissionFragmentListener,
    ZapIntroductionFragment.ZapIntroductionFragmentListener, BaseLoginActivity() {

    lateinit var mBinding: ActivityUserOnboardingBinding
    val userOnboardingViewModel: UserOnboardingViewModel by viewModels()

    var logRegistrationEvent = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        mBinding = DataBindingUtil.setContentView(this, R.layout.activity_user_onboarding)
        setContentView(mBinding.root)
        val navHost =
            supportFragmentManager.findFragmentById(R.id.onboarding_nav_host_container) as NavHostFragment
        val navController = navHost.navController
        val navInflater = navController.navInflater
        val bundle = Bundle()
        bundle.putBoolean(PhoneNumberSignupFragment.isLogginIn, isLoggingIn)
        bundle.putString(PhoneNumberSignupFragment.profilePictureUrl, profilePicUrl)
        bundle.putString(
            PhoneNumberSignupFragment.userCountryCodeName,
            userCountryCodeName ?: DEFAULT_COUNTRY_CODE
        )
        bundle.putString(PhoneNumberSignupFragment.userName, userName)
        if (AuthUtils.isUserTokenPresent()) {
            bundle.putBoolean(PhoneNumberSignupFragment.isLogginIn, true)
        }

            val navGraph = navInflater.inflate(R.navigation.onboarding_container_nav_graph)
            when (onboardingStage) {
                OnboardingUtils.OnboardingStage.ADD_BIRTHDATE -> {
                    navGraph.setStartDestination(R.id.addBirthdayFragment)
                }
                else -> {
                    navGraph.setStartDestination(R.id.phoneNumberSignupFragment)
                }
            }
            navController.setGraph(navGraph, bundle)

        startIntroVideoDownload()
    }


    override fun onStart() {
        super.onStart()
        if (OnboardingUtils.getHasUserOnboarded()) {
            syncContactsIfRequired(UserUtil.getUserContactListSharingPreference())
        }
    }

    override fun onBackPressed() {
        //super.onBackPressed()
    }

    private fun wireObserver() {
        viewModel.meResponse.observe(this, Observer {
            if (it != null) {
                onMeDataReceived(it)
            }
        })

        userOnboardingViewModel.clubDetailsUpdateResponse.observe(this) {
            when (it) {
                is Success<ClubDetailsResponse> -> {
                    startActivity(HomeActivity.getIntent(this))
                    finish()
                }
                is Loading -> {
                }
                is Failed -> {
                }

                else -> {}
            }
        }

        userOnboardingViewModel.onboardUserResponse.observe(this) {
            when (it) {
                is Success<MeResponse> -> {
                    mBinding.progressBar.visibility= View.GONE
                    AppsFlyerLib.getInstance().logEvent(this, "af_profile_creation", null);
                    saveMeData(it.data)
                    logRegistrationEvent = true
                }
                is Loading -> {
                    mBinding.progressBar.visibility= View.VISIBLE
                }
                is Failed -> {
                    //mBinding.continueButton.isEnabled = true
                }
                else -> {

                }
            }
        }
    }

    private fun startAdditionalOnboarding(meResponse: MeResponse) {
        // if app has restarted atleast once then this additional onboarding is never required.
        syncContactsIfRequired(UserUtil.getUserContactListSharingPreference())

        if (UserUtil.hasZapFeatureFlagEnabled().not()) {
            // if user does not have zap feature enable,
            // no further action required.
            return
        }
        val currentClub =
            meResponse.data.clubs.firstOrNull { it._id == AuthPrefsUtil.getPrimaryClubId() }

        if (currentClub?.gender.isNullOrEmpty() && OnboardingUtils.isGenderUpdated().isEmpty()) {
            showAddGender()
        }
    }


    private fun showSyncContactListPage(contactList: UserUtil.ContactListSharingPreference) {
        mBinding.onboardingNavHostContainer.visibility = View.VISIBLE
        val syncContactListFragment =
            SyncContactListFragment.newInstance(contactList = contactList)
        supportFragmentManager.commit {
            replace(
                R.id.onboarding_nav_host_container,
                syncContactListFragment,
                SyncContactListFragment.TAG
            )
        }
    }

    fun showAddGender() {
        mBinding.onboardingNavHostContainer.visibility = View.VISIBLE
        val genderFragment =
            GenderSelectionFragment.newInstance(true)

        if (supportFragmentManager.findFragmentByTag(GenderSelectionFragment.TAG) == null) {
            supportFragmentManager.commit {
                replace(
                    R.id.onboarding_nav_host_container,
                    genderFragment,
                    GenderSelectionFragment.TAG
                )
            }
        }
    }


    fun syncContactsIfRequired(contactList: UserUtil.ContactListSharingPreference) {
        if (contactList == UserUtil.ContactListSharingPreference.SYNCED) {
            // if contacts are already synced
            // no further action required.
            showRecommendationsPage()
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (PermissionHelper.shouldAskPermission() && !PermissionHelper.hasPermissionsGranted(
                    this, listOf(Manifest.permission.READ_CONTACTS)
                )
            ) {
                when (contactList) {
                    UserUtil.ContactListSharingPreference.OPTIONAL -> {
                        if (OnboardingUtils.hasShownContactSyncPage().not()) {
                            showSyncContactListPage(contactList)
                        }
                    }

                    UserUtil.ContactListSharingPreference.MANDATORY -> {
                        showSyncContactListPage(contactList)
                    }

                    else -> {
                        startContactSyncWorker()
                        showRecommendationsPage()
                    }
                }

            } else {
                // if you already have contacts sync permission
                startContactSyncWorker()
                showRecommendationsPage()
            }
        } else {
            // Android version below M we don't need runtime permission
            startContactSyncWorker()
            showRecommendationsPage()
        }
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
                    saveMeData(meData)
                    //goToHome()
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

    fun onboardUser() {
        // If user has already onboarded call the PATCH API for existing user.
        if (OnboardingUtils.getHasUserOnboarded()) {
            userOnboardingViewModel.updateClubDetails(
                this,
                AuthPrefsUtil.getPrimaryClubId()
            )
        } else {
            userOnboardingViewModel.onboardUser(this)
        }

//        OnboardingUtils.saveUserAddedGraduationInfo(
//            GraduationInfo(
//                userOnboardingViewModel.selectedInstitute,
//                userOnboardingViewModel.graduationStatus
//            )
//        )
    }

    fun saveMeData(
        meData: MeResponse
    ) {
        saveMeResponse(meData)
        OnboardingUtils.saveUserOnboardedState(true)
        Util.updateUserProfileOnMixPanel(this)
        startAdditionalOnboarding(meData)
    }

    fun goToHome() {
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
        var userCountryCodeName: String? = "in"
        var profilePicUrl: String? = ""
        var userName: String? = ""
        var onboardingStage: OnboardingUtils.OnboardingStage = ENTER_PHONE_NUMBER


        @JvmStatic
        fun newInstance(
            isLoggingInValue: Boolean = false,
            userCountryCodeNameValue: String? = DEFAULT_COUNTRY_CODE,
            profilePicUrlValue: String? = "",
            userHandleValue: String? = "",
            onboardingStageValue: OnboardingUtils.OnboardingStage = ENTER_PHONE_NUMBER
        ): UserOnBoardingActivity {
            return UserOnBoardingActivity().apply {
                isLoggingIn = isLoggingInValue
                profilePicUrl = profilePicUrlValue
                userName = userHandleValue
                onboardingStage = onboardingStageValue
                userCountryCodeName = userCountryCodeNameValue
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


    override fun showPnPermissionPage() {
        if (UserUtil.shouldShowPnPermissionPage(this)) {
            mBinding.onboardingNavHostContainer.visibility = View.VISIBLE
            supportFragmentManager.commit {
                replace(
                    R.id.onboarding_nav_host_container,
                    PNPermissionFragment(),
                    PNPermissionFragment.TAG
                )

            }
        } else {
            showZapIntroductionFragment()
        }
    }

    override fun showZapIntroductionFragment() {
        if (OnboardingUtils.shouldShowZapIntroductionFragment(viewModel)) {
            mBinding.onboardingNavHostContainer.visibility = View.VISIBLE
            supportFragmentManager.commit {
                replace(
                    R.id.onboarding_nav_host_container,
                    ZapIntroductionFragment(),
                    ZapIntroductionFragment.TAG
                )
            }
        } else {
            finishAdditionalOnboardingAndRestartApp()
        }
    }

    override fun finishAdditionalOnboardingAndRestartApp() {
        //todo
//        mBinding.onboardingNavHostContainer.visibility = View.GONE
//        val zapIntroFragment: Fragment? = supportFragmentManager.findFragmentByTag( ZapIntroductionFragment.TAG)
//        supportFragmentManager.commit(true) {
//            zapIntroFragment?.let { remove(it) }
//        }
        goToHome()
    }

    override fun showSyncContactBlockerPage() {
        supportFragmentManager.commit {
            replace(
                R.id.onboarding_nav_host_container,
                MandatorySyncContactsFragment(),
                MandatorySyncContactsFragment.TAG
            )
        }
    }

    // TODO
    // make this into navgraph and show screens using better logic there.
    // Don't control the logic through HomeActivity for each screen individually.
    override fun showRecommendationsPage() {
        if (UserUtil.shouldShowRecommendation()) {
            mBinding.onboardingNavHostContainer.visibility = View.VISIBLE
            supportFragmentManager.commit {
                replace(R.id.onboarding_nav_host_container, FollowUserRecommendationFragment())
            }
        } else {
            showAddBestiesPage()
        }
    }

    override fun showAddBestiesPage() {
        if (false && UserUtil.shouldShowAddBestie()) {
            mBinding.onboardingNavHostContainer.visibility = View.VISIBLE
            supportFragmentManager.commit {
                replace(
                    R.id.onboarding_nav_host_container,
                    AddBestiesFragment(),
                    AddBestiesFragment.TAG
                )
            }
        } else {
            showPnPermissionPage()
        }

    }

    override fun showRequestReadContactMandatoryPage() {
        mBinding.onboardingNavHostContainer.visibility = View.VISIBLE
        val syncContactListFragment =
            SyncContactListFragment.newInstance(contactList = UserUtil.ContactListSharingPreference.MANDATORY)
        supportFragmentManager.commit {
            replace(
                R.id.onboarding_nav_host_container,
                syncContactListFragment,
                SyncContactListFragment.TAG
            )
        }
    }

    fun startContactSyncWorker() {
        val workManager = WorkManager.getInstance(this)
        val workRequest =
            ContactSyncWorker.buildRequest(ContactSyncWorker.CONTACT_SYNC_FOR_RECOMMENDATION)
        workManager.enqueue(workRequest)
    }

    fun onGenderAdded() {
        mBinding.onboardingNavHostContainer.visibility = View.GONE
        val genderFragment: Fragment? =
            supportFragmentManager.findFragmentByTag(GenderSelectionFragment.TAG)
        supportFragmentManager.commit(true) {
            genderFragment?.let { remove(it) }
        }
        showRecommendationsPage()
    }

    fun onOnBoardingCompleted() {
        syncContactsIfRequired(UserUtil.getUserContactListSharingPreference())
    }

    override fun onPause() {
        super.onPause()
        AnalyticsApiImpl.mixpanelLogger.flushAllEvents()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (logRegistrationEvent) {
            AppsFlyerLib.getInstance().logEvent(baseContext, AFInAppEventType.COMPLETE_REGISTRATION, null);
        }
    }

}
