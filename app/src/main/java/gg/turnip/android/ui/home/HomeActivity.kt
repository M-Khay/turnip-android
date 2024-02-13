package gg.turnip.android.ui.home

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.ConnectivityManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.View
import androidx.activity.viewModels
import androidx.core.content.res.ResourcesCompat
import androidx.core.os.ConfigurationCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import androidx.fragment.app.commitNow
import androidx.lifecycle.Observer
import androidx.viewpager2.widget.ViewPager2
import androidx.work.WorkManager
import com.appsflyer.AppsFlyerConversionListener
import com.appsflyer.AppsFlyerLib
import com.appsflyer.deeplink.DeepLinkListener
import com.appsflyer.deeplink.DeepLinkResult
import com.google.android.gms.tasks.OnCompleteListener
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.dynamiclinks.PendingDynamicLinkData
import com.google.firebase.messaging.FirebaseMessaging
import com.rooms.impl.TurnipRoomAPI
import com.rooms.network.remote.data.MeResponse
import com.rooms.ui.navcontainer.RoomContainerFragment
import com.rooms.ui.navcontainer.ZapContainerFragment
import com.rooms.ui.signInDialog.SignInDialogFragment
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.ui.zap.data.AppDeepLinks
import com.turnipstyle.UiUtil.dpToPx
import com.turnipstyle.util.RandomUtils.getUniqueDeviceId
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.android.ContactSyncWorker
import gg.turnip.android.R
import gg.turnip.android.application.TurnipApplication
import gg.turnip.android.attributionpartner.AttributionApi
import gg.turnip.android.databinding.ActivityMainBinding
import gg.turnip.android.network.data.EditFeatureResponse
import gg.turnip.android.network.data.SyncFCMTokenRequest
import gg.turnip.android.ui.BaseLoginActivity
import gg.turnip.android.ui.onBoarding.GenderSelectionFragment
import gg.turnip.android.ui.onBoarding.PNPermissionFragment
import gg.turnip.android.ui.onBoarding.UserOnBoardingActivity
import gg.turnip.android.ui.onBoarding.ZapIntroductionFragment
import gg.turnip.android.ui.onBoarding.add_bestie.AddBestiesFragment
import gg.turnip.android.ui.onBoarding.contact_sync.SyncContactListFragment
import gg.turnip.android.ui.onBoarding.dialogbox.MandatorySyncContactsFragment
import gg.turnip.android.ui.onBoarding.followrecommendation.FollowUserRecommendationFragment
import gg.turnip.android.util.Constants.FCM_TOKEN
import gg.turnip.android.util.Constants.INITIATED_AT
import gg.turnip.android.util.OnboardingUtils
import gg.turnip.android.util.Util
import gg.turnip.android.util.Util.getDeepLinkValue
import gg.turnip.api.StreamerApi
import gg.turnip.app.update.AppUpdateApi
import gg.turnip.app.update.DownloadState
import gg.turnip.app.update.UpdateType
import gg.turnip.auth.helper.activity.SignInActivity
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.auth.util.AuthUtils
import gg.turnip.auth.util.Constants.FEATURE_ROOMS
import gg.turnip.auth.util.Constants.FEATURE_STREAMER
import gg.turnip.auth.util.Constants.FEATURE_ZAPS
import gg.turnip.auth.util.Prefs
import gg.turnip.auth.util.UserUtil
import gg.turnip.auth.util.UserUtil.ContactListSharingPreference
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.in_app_notification.InAppNotificationApi
import gg.turnip.platform.App
import gg.turnip.platform.TurnipActivity
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.streamer.BuildConfig
import gg.turnip.streamer.StreamerNavHostFragment
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.data.InAppAction
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.*
import gg.turnip.streamer.utils.Constants.ACTION
import gg.turnip.streamer.utils.Constants.DESCRIPTION
import gg.turnip.streamer.utils.Constants.MESSAGE_ID
import gg.turnip.streamer.utils.Constants.TITLE
import okhttp3.ResponseBody
import java.util.*
import kotlin.collections.set


class HomeActivity : BaseLoginActivity(), TurnipActivity,
    SyncContactListFragment.SyncContactFragmentListListener,
    FollowUserRecommendationFragment.FollowUserRecommendationFragmentListener,
    AddBestiesFragment.AddBestieFragmentListener,
    PNPermissionFragment.PNPermissionFragmentListener,
    ZapIntroductionFragment.ZapIntroductionFragmentListener {
    private val streamerSharedViewModel: StreamerSharedViewModel by viewModels()
    private var appUpdateType: UpdateType = UpdateType.APP_STORE
    private var firebaseToken: String? = null
    private var fragmentsAdapter: HomeActivityAdapter? = null
    private var hasAppRestartedAtleastOnce: Boolean = false

    var previousTab : Int = 0

    lateinit var mBinding : ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("Mukesh", "onCreate: HomeActivity")
        mBinding = DataBindingUtil.setContentView(this,R.layout.activity_main)
        setContentView(mBinding.root)
        TurnipPlatformApiImpl.getApp().getAPI(AttributionApi::class.java)?.getFirebaseDynamicLink(
            this, dynamicLinkSuccessCallback, dynamicLinkFailureCallback
        )
        mBinding.bottomNavigationMenu.itemIconTintList = null
        mBinding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                when (position) {
                    0 -> mBinding.bottomNavigationMenu.selectedItemId = R.id.navigation_zap
                    1 -> mBinding.bottomNavigationMenu.selectedItemId = R.id.explore_zap
                    2 -> mBinding.bottomNavigationMenu.selectedItemId = R.id.notification
                    3 -> mBinding.bottomNavigationMenu.selectedItemId = R.id.navigation_room
                    4 -> mBinding.bottomNavigationMenu.selectedItemId = R.id.navigation_streamer
                }
            }
        })
        mBinding.bottomNavigationMenu.setOnNavigationItemSelectedListener {
            when (it.itemId) {
                R.id.navigation_zap -> {
                    previousTab = it.itemId
                    if (mBinding.viewPager.currentItem == 0) {
                        fragmentsAdapter?.refreshPageOnSameTabClick(HomeActivityAdapter.TabName.ZAP_FRIEND_FEED)
                    }
                    mBinding.viewPager.setCurrentItem(0, false)
                    return@setOnNavigationItemSelectedListener true
                }
                R.id.explore_zap -> {
                    previousTab = it.itemId
                    if (mBinding.viewPager.currentItem == 1) {
                        fragmentsAdapter?.refreshPageOnSameTabClick(HomeActivityAdapter.TabName.ZAP_EXPLORE_FEED)
                    }
                    mBinding.viewPager.setCurrentItem(1, false)
                    return@setOnNavigationItemSelectedListener true
                }
                R.id.notification -> {
                    mBinding.bottomNavigationMenu.menu.findItem(R.id.notification).icon =
                        ResourcesCompat.getDrawable(
                            resources,
                            R.drawable.bottom_navigation_notification_read_selector,
                            null
                        )
                    mBinding.viewPager.setCurrentItem(2, false)
                    return@setOnNavigationItemSelectedListener true
                }
                R.id.navigation_room -> {
                    mBinding.viewPager.setCurrentItem(3, false)
                    return@setOnNavigationItemSelectedListener true

                }
                R.id.navigation_streamer -> {
                    mBinding.viewPager.setCurrentItem(4, false)
                    return@setOnNavigationItemSelectedListener true
                }
            }
            false
        }
        try {
            setUpInAppHeaderNotificationView()
            setUpInAppFloatingNotificationView()
        } catch (ise: IllegalStateException) {
            TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                ?.logExceptionWithMessage(ise, "HomeActivity OnCreate()")
        }
        syncFirebaseToken()
        startIntroVideoDownload()

        initAppsFlyerListener()
    }

    private fun initAppsFlyerListener() {
        AppsFlyerLib.getInstance().subscribeForDeepLink(DeepLinkListener { deepLinkResult ->
            val dlStatus = deepLinkResult.status
            if (dlStatus == DeepLinkResult.Status.FOUND) {
                getDeepLinkValue(deepLinkResult)?.let { link ->
                    if (deepLinkResult.deepLink.getStringValue("is_deferred") == "false") {
                        Handler(Looper.getMainLooper()).postDelayed({
                            openAppLinks(link)
                        },500)                    }
                }
            } else if (dlStatus == DeepLinkResult.Status.NOT_FOUND) {
                android.util.Log.d(TurnipApplication.TAG, "Deep link not found")
                return@DeepLinkListener
            } else {
                // dlStatus == DeepLinkResult.Status.ERROR
                val dlError = deepLinkResult.error
                android.util.Log.d(
                    TurnipApplication.TAG,
                    "There was an error getting Deep Link data: $dlError"
                )
                return@DeepLinkListener
            }
        })

        AppsFlyerLib.getInstance().registerConversionListener(this, object :
            AppsFlyerConversionListener {
            override fun onConversionDataSuccess(p0: MutableMap<String, Any>?) {
                android.util.Log.d(TurnipApplication.TAG, "onConversionDataSuccess: $p0")
            }

            override fun onConversionDataFail(p0: String?) {
                android.util.Log.d(TurnipApplication.TAG, "onConversionDataFail: $p0")
            }

            override fun onAppOpenAttribution(p0: MutableMap<String, String>?) {
                android.util.Log.d(TurnipApplication.TAG, "onAppOpenAttribution: $p0")
            }

            override fun onAttributionFailure(p0: String?) {
                android.util.Log.d(TurnipApplication.TAG, "onAttributionFailure: $p0")
            }

        })
    }

    override fun onStart() {
        super.onStart()
         subscribeNotificaitionCounter()
    }

    override fun onStop() {
        super.onStop()
        unSubscribeNotificationCounter()
    }


    private fun setupDefaultTabsView() {
        setupViewPager()
        mBinding.bottomNavigationMenu.menu.findItem(R.id.navigation_zap).isVisible = false
        mBinding.bottomNavigationMenu.menu.findItem(R.id.explore_zap).isVisible = false
        mBinding.bottomNavigationMenu.menu.findItem(R.id.notification).isVisible = false
        mBinding.bottomNavigationMenu.menu.findItem(R.id.navigation_room).isVisible = true
        mBinding.bottomNavigationMenu.menu.findItem(R.id.navigation_streamer).isVisible = true
        mBinding.bottomNavigationMenu.selectedItemId = R.id.navigation_room
        if (AuthPrefsUtil.isUserTokenPresent().not()) {
            mBinding.bottomNavigationMenu.background =
                resources.getDrawable(R.drawable.background_bottomnav_menu_logedout_state)
        }

    }

    private fun setupViewPager() {
        if (fragmentsAdapter == null) {
            fragmentsAdapter = HomeActivityAdapter(this)
            mBinding.viewPager.adapter = fragmentsAdapter
            mBinding.viewPager.isUserInputEnabled = false
        }
    }

    private fun updateTabsVisibility() {
        setupViewPager()
        val hasStreamAccess = Prefs.getBoolean(FEATURE_STREAMER)
        mBinding.bottomNavigationMenu.menu.findItem(R.id.navigation_streamer).isVisible = hasStreamAccess
        if (hasStreamAccess) {
            mBinding.bottomNavigationMenu.selectedItemId = R.id.navigation_streamer
        }
        val hasRoomAccess = Prefs.getBoolean(FEATURE_ROOMS)
        mBinding.bottomNavigationMenu.menu.findItem(R.id.navigation_room).isVisible = hasRoomAccess
        if (hasRoomAccess) {
            mBinding.bottomNavigationMenu.selectedItemId = R.id.navigation_room
        }
        if (Prefs.getBoolean(FEATURE_ZAPS).not()) {
            mBinding.bottomNavigationMenu.menu.findItem(R.id.navigation_zap).isVisible = false
            mBinding.bottomNavigationMenu.menu.findItem(R.id.explore_zap).isVisible = false
            mBinding.bottomNavigationMenu.menu.findItem(R.id.notification).isVisible = false
            mBinding.bottomNavigationMenu.selectedItemId = R.id.navigation_room
        } else {
            mBinding.bottomNavigationMenu.menu.findItem(R.id.navigation_zap).isVisible = true
            mBinding.bottomNavigationMenu.menu.findItem(R.id.explore_zap).isVisible = true
            mBinding.bottomNavigationMenu.menu.findItem(R.id.notification).isVisible = true
            mBinding.bottomNavigationMenu.selectedItemId = R.id.navigation_zap
        }
        if (AuthPrefsUtil.isUserTokenPresent()) {
            mBinding.bottomNavigationMenu.background =
                resources.getDrawable(R.drawable.turnip_bottomnavigation_background)
        }
        overrideSelectedTabPosition?.let {
            overrideSelectedTabPosition = null
            shouldShowOverriddenTab(it)
        }
    }

    // check using SharePreference if user has that FeatureFlag  enabled,
    // before showing the respective tab
    private fun shouldShowOverriddenTab(tabName: HomeActivityAdapter.TabName) {
        when (tabName) {
            HomeActivityAdapter.TabName.ZAP_FRIEND_FEED, HomeActivityAdapter.TabName.ZAP_EXPLORE_FEED -> {
                if (UserUtil.hasZapFeatureFlagEnabled()) {
                    mBinding.viewPager.setCurrentItem(tabName.value, false)
                }
            }
            HomeActivityAdapter.TabName.ROOM -> {
                if (UserUtil.hasRoomFeatureFlagEnabled()) {
                    mBinding.viewPager.setCurrentItem(tabName.value, false)
                }
            }
            else -> {

            }
        }
    }

    private fun syncFirebaseToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener(OnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w(TAG, "Fetching FCM registration token failed", task.exception)
                return@OnCompleteListener
            }
            // Get current FCM registration token
            firebaseToken = task.result
            if (Prefs.getString(FCM_TOKEN) != firebaseToken && AuthUtils.isUserTokenPresent()) {
                //send token to server.
                val deviceID = Settings.Secure.getString(
                    applicationContext.contentResolver, Settings.Secure.ANDROID_ID
                )

                val syncFCMTokenRequest = SyncFCMTokenRequest(firebaseToken ?: "", deviceID)
                firebaseToken?.let {
                    viewModel.syncFCMToken(syncFCMTokenRequest, this)
                }
            }
        })
    }

    override fun onResume() {
        super.onResume()
        checkForUpdate()
    }


    private fun setUpInAppHeaderNotificationView() {
        val fragmentTransaction = supportFragmentManager.beginTransaction()
        val inAppHeaderNotificationFragment =
            App.getAPI(InAppNotificationApi::class.java)?.getInAppHeaderNotificationFragment()

        inAppHeaderNotificationFragment?.let {
            if (inAppHeaderNotificationFragment.isAdded.not()) {
                fragmentTransaction.replace(
                    R.id.in_app_header_notification_container, it
                )
                fragmentTransaction.commitAllowingStateLoss()
            }
        }
    }

    private fun setUpInAppFloatingNotificationView() {
        val fragmentTransaction = supportFragmentManager.beginTransaction()
        val inAppFloatingNotificationFragment =
            App.getAPI(InAppNotificationApi::class.java)?.getInAppFloatingNotificationFragment()
        inAppFloatingNotificationFragment?.let {
            if (it.isAdded.not()) {
                fragmentTransaction.replace(
                    R.id.in_app_floating_notification_container, it
                )
                fragmentTransaction.commitAllowingStateLoss()
            }
        }
    }

    override fun toggleBottomNavigationViewVisibility(visibility: Boolean) {
        mBinding.bottomNavigationMenu.visibility = if (visibility) View.VISIBLE else View.GONE
    }

    override fun switchBottomNaviationTab(tabNumber: Int) {
        mBinding.viewPager.setCurrentItem(tabNumber, false)
    }

    override fun switchToPreviousTab() {
        mBinding.bottomNavigationMenu.selectedItemId = previousTab
    }

    private fun wireObserver() {
        viewModel.meResponse.observe(this, Observer {
            onMeDataReceived(it)
        })

        // To update firebase token when you login to the app from ProfileFragment
        // or StreamerSetupFragment,
        streamerSharedViewModel.meDataSaved.observe(this, Observer {
            if (it != null) {
                syncFirebaseToken()
                streamerSharedViewModel.meDataSaved.postValue(null)
            }
        })

        viewModel.syncFirebaseToken.observe(this, Observer {
            when (it) {
                is Success<ResponseBody?> -> {
                    Prefs.putString(FCM_TOKEN, firebaseToken ?: "")
                    viewModel.syncFirebaseToken.postValue(null)
                }
                else -> {}
            }
        })

        viewModel.zapResponse.observe(this, Observer {
            when (it) {
                is Success<EditFeatureResponse?> -> {
                    saveFeatureFlags(it.data?.data?.featureFlags)
                }
                is Failed -> {
                }
                else -> {}
            }
        })
    }


    private fun updateViewsAfterMeDataReceived() {
        if (AuthUtils.isUserLoggedIn()) {
            mBinding.loginZapsFeedView.root.visibility = View.GONE
        } else {
            mBinding.loginZapsFeedView.root.visibility = View.VISIBLE
        }
        updateTabsVisibility()
        // if contact list is not synced yet.
        checkForPendingDeepLinks()
    }

    private fun checkForPendingDeepLinks() {
        Handler(Looper.getMainLooper()).postDelayed({
        if (isFinishing.not() && supportFragmentManager.findFragmentByTag(ZapIntroductionFragment.TAG)?.isVisible != true)
            Util.openLink?.let {
                openAppLinks(it)
                Util.openLink = null
            }},500)
    }


    private fun onMeDataReceived(it: StatefulResult<LiveEvent<MeResponse>>) {
        when (it) {
            is Success<LiveEvent<MeResponse>> -> {
                val meData = it.data.getContentIfNotHandled()
                meData?.let {
                    hideShowLoader(false)
                    saveMeResponse(meData)
                    showEnterPhoneNumberScreenIfRequired(
                        meData.data.phoneNumberRequired,
                        meData.data.profilePicUrl,
                        meData.data.name
                    )
                    showEnterBirthdateFragmentIfRequired(
                        UserUtil.shouldShowEnterBirthdayPage(
                            AuthPrefsUtil.getPrimaryClubId()
                        )
                    )
                    startAdditionalOnboarding(it)
                    App.getAPI(TurnipRoomAPI::class.java)?.onLoginStateChanged()
                    App.getAPI(StreamerApi::class.java)?.onLoginStateChanged()
                    updateUserIdOnMixpanel()
                    updateUserProfileOnMixPanel()
                    updateViewsAfterMeDataReceived()
                }
            }

            is Failed -> {
                hideShowLoader(false)
            }
            else -> {}
        }
    }

    private fun showEnterBirthdateFragmentIfRequired(shouldShowEnterBirthdayPage: Boolean) {
        if (shouldShowEnterBirthdayPage) {
            startActivity(
                Intent(
                    this,
                    UserOnBoardingActivity.newInstance(
                        true,
                        null,
                        null,
                        OnboardingUtils.OnboardingStage.ADD_BIRTHDATE
                    )::class.java
                )
            )
            finish()
        }
    }

    private fun showEnterPhoneNumberScreenIfRequired(
        phoneNumberRequired: Boolean, profilePicUrl: String?, userName: String?
    ) {
        if (phoneNumberRequired) {
            startActivity(
                Intent(
                    this,
                    UserOnBoardingActivity.newInstance(true, profilePicUrl, userName)::class.java
                )
            )
            finish()
        }
    }


    private fun syncContactsIfRequired(contactList: ContactListSharingPreference) {
        if (contactList == ContactListSharingPreference.SYNCED) {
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
                    ContactListSharingPreference.OPTIONAL -> {
                        if (OnboardingUtils.hasShownContactSyncPage().not()) {
                            showSyncContactListPage(contactList)
                        }
                    }
                    ContactListSharingPreference.MANDATORY -> {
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

    private fun startAdditionalOnboarding(meResponse: MeResponse) {
        // if app has restarted atleast once then this additional onboarding is never required.
        if (hasAppRestartedAtleastOnce.not())
            syncContactsIfRequired(UserUtil.getUserContactListSharingPreference())

        if (UserUtil.hasZapFeatureFlagEnabled().not()) {
              // if user does not have zap feature enable,
              // no further action required.
              return
          }
        val currentClub = meResponse.data.clubs.firstOrNull { it._id == AuthPrefsUtil.getPrimaryClubId() }

        if(currentClub?.gender.isNullOrEmpty() && OnboardingUtils.isGenderUpdated().isEmpty()) {
            showAddGender()
        }
    }

    @SuppressLint("MissingSuperCall")
    override fun onNewIntent(intent: Intent?) {
        val action: String? = intent?.getStringExtra(ACTION)
        action.let {
            if (openAppLinks(action)) {
                return
            }
            if (intent?.getStringExtra(INITIATED_AT) == "PN") {
                logPNReceived(action, intent)
            }
            when (it) {
                InAppAction.OPEN_ROOM.action -> {
                    if (UserUtil.hasRoomFeatureFlagEnabled()) {
                        if (mBinding.bottomNavigationMenu.selectedItemId != R.id.navigation_room) {
                            mBinding.bottomNavigationMenu.selectedItemId = R.id.navigation_room
                        }

                        supportFragmentManager.findFragmentByTag("f" + mBinding.viewPager.currentItem)
                            ?.run {
                                (this as? RoomContainerFragment)?.onNewIntent(intent)
                            }
                    } else {
                        //do nothing
                    }
                }

                InAppAction.OPEN_ZAP.action, InAppAction.OPEN_PROFILE.action, InAppAction.FOLLOW_REQUEST.action -> {
                    if (UserUtil.hasZapFeatureFlagEnabled()) {
                        if (mBinding.bottomNavigationMenu.selectedItemId != R.id.navigation_zap) {
                            mBinding.bottomNavigationMenu.selectedItemId = R.id.navigation_zap
                        }
                        supportFragmentManager.findFragmentByTag("f" + mBinding.viewPager.currentItem)
                            ?.run {
                                (this as? ZapContainerFragment)?.onNewIntent(intent)
                            }
                    } else {
                        //do nothing
                    }

                }
                else -> {
                    when (mBinding.viewPager.currentItem) {
                        3 -> {
                            supportFragmentManager.findFragmentByTag("f" + mBinding.viewPager.currentItem)
                                ?.run {
                                    this as RoomContainerFragment
                                    onNewIntent(intent)
                                }
                        }
                        4 -> {
                            supportFragmentManager.findFragmentByTag("f" + mBinding.viewPager.currentItem)
                                ?.run {
                                    this as StreamerNavHostFragment
                                    onNewIntent(intent)
                                }
                        }
                        else -> {
                        }
                    }
                }
            }
        }
        super.onNewIntent(intent)
    }

    private fun openAppLinks(deeplink: String?): Boolean {
        val isZapEnabled :Boolean = Prefs.getBoolean(FEATURE_ZAPS)
        return if (deeplink == null) {
            false
        } else if (deeplink == AppDeepLinks.OPEN_IN_APP.basePath && isZapEnabled) {
            mBinding.bottomNavigationMenu.selectedItemId = R.id.notification
             true
        } else if (deeplink == AppDeepLinks.OPEN_FRIENDS_FEED.basePath && isZapEnabled) {
            mBinding.bottomNavigationMenu.selectedItemId = R.id.navigation_zap
            true
        } else if (deeplink == AppDeepLinks.OPEN_EXPLORE_FEED.basePath && isZapEnabled) {
            mBinding.bottomNavigationMenu.selectedItemId = R.id.explore_zap
            true
        } else {
            if (fragmentsAdapter?.zapContainerFragment?.isInitialized() == true) {
                fragmentsAdapter?.zapContainerFragment?.value?.openAppDeepLink(deeplink)
            } else {
                fragmentsAdapter?.roomContainerFragment?.value?.launchDeepLink(deeplink)
            }
            false
        }
    }

    private fun logPNReceived(action: String?, intent: Intent) {
        val title = intent.getStringExtra(TITLE) ?: ""
        val desc = intent.getStringExtra(DESCRIPTION) ?: ""
        val messageId = intent.getStringExtra(MESSAGE_ID) ?: ""
        val deviceId = getUniqueDeviceId(this)
        ZapEventTrackerHelper(applicationContext).trackPNClick(
            action,
            title,
            messageId,
            deviceId,
            desc
        )
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            SignInActivity.RC_SIGN_IN -> {
                val token = data?.getStringExtra(SignInActivity.ACCESS_TOKEN)
                token?.let {
                    val type = data.getStringExtra("type")
                    if (type == SignInActivity.GOOGLE_SIGN_IN) {
                        onGoogleAccessToken(it)
                    } else if (type == SignInActivity.FB_SIGN_IN) {
                        onFBAccessToken(it)
                    }
                }
            }
            APP_UPDATE_REQUEST_CODE -> TurnipPlatformApiImpl.getApp()
                .getAPI<AppUpdateApi>(AppUpdateApi::class.java)?.handleUpdateResponse(
                    this, APP_UPDATE_REQUEST_CODE, resultCode, inAppUpdateCallback
                ) { versionCode ->
                    updateChecked = true
                    Prefs.putInt(Constants.UPDATE_VERSION_CODE, versionCode)
                }
        }

    }

    private fun hideShowLoader(show: Boolean) {
        mBinding.homeProgressBar.visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun onFBAccessToken(token: String) {
        hideShowLoader(true)
//        viewModel.syncFBAccessToken(token, this)
    }

    private fun onGoogleAccessToken(token: String) {
        hideShowLoader(true)
        viewModel.syncGoogleAccessToken(token, activity = this)
    }


    private val dynamicLinkSuccessCallback = OnSuccessListener<PendingDynamicLinkData?> {
        startApp( it)
    }

    private val dynamicLinkFailureCallback = OnFailureListener {
        startApp( null)
    }

    private fun startApp(
       pendingDynamicLinkData: PendingDynamicLinkData?
    ) {
        Prefs.putBoolean(Constants.IS_FIRST_TIME_USER, false)
        wireObserver()
        wireListener()

        if (AuthUtils.isUserTokenPresent() ) {
            viewModel.getMeData(AuthUtils.getAccessToken(), this)
        } else {
            setupDefaultTabsView()
        }
    }

    private fun restartApp() {
        hasAppRestartedAtleastOnce = true
        startApp( null)
    }

    private fun wireListener() {
        mBinding.loginZapsFeedView.btnSignup.setOnClickListener {
            initiateLogin(false)
        }
        mBinding.loginZapsFeedView.ivProfile.setOnClickListener {
            initiateLogin(false)
        }

        mBinding.syncContactFragmentView.setOnClickListener {
            // do nothing
            // this is just implemented to prevent clicks passing
            // from overlying fragment to underlying zap view.
        }

    }


    private fun initiateLogin(isLoggingIn: Boolean) {
        val loginDialog = SignInDialogFragment.newInstance(isLoggingIn)
        loginDialog.show(supportFragmentManager, "login_fragment")
    }

    fun checkForUpdate() {
        if (!BuildConfig.DEBUG && (!updateChecked || appUpdateType == UpdateType.BLOCKING)) {
            TurnipPlatformApiImpl.getApp().getAPI<AppUpdateApi>(AppUpdateApi::class.java)
                ?.checkForUpdate(
                    this,
                    APP_UPDATE_REQUEST_CODE,
                    Prefs.getInt(Constants.UPDATE_VERSION_CODE),
                    inAppUpdateCallback
                )
        }
    }

    private var updateChecked = false

    private val inAppUpdateCallback = fun(state: DownloadState, updateType: UpdateType) {
        appUpdateType = updateType

        if (appUpdateType == UpdateType.NON_BLOCKING && state == DownloadState.DOWNLOADED) {

            AlertDialog.Builder(this, gg.turnip.streamer.R.style.AlertDialogTheme)
//                .setTitle(this.getString(R.string.stop_streaming))
                .setMessage("Turnip just downloaded an update.").setPositiveButton(
                    "Reload"
                ) { dialog, which ->
                    TurnipPlatformApiImpl.getApp()
                        .getAPI<AppUpdateApi>(AppUpdateApi::class.java)
                        ?.run {
                            restartApp()
                            unRegisterFlexibleUpdateListener()
                        }
                } // A null listener allows the button to dismiss the dialog and take no further action.
                .setNegativeButton(android.R.string.no, null).create().show()
        }
    }

    private fun subscribeNotificaitionCounter() {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.subscribeNotificationsCount(
                AuthPrefsUtil.getPrimaryClubId(), AuthPrefsUtil.getUserId(),
                notificationCountListener)
    }

    private fun unSubscribeNotificationCounter() {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.subscribeNotificationsCount(
                AuthPrefsUtil.getPrimaryClubId(), AuthPrefsUtil.getUserId(),
                notificationCountListener)
    }

    private val notificationCountListener = object :ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
                snapshot.getValue(Int::class.java)?.let {
                    if (it > 0) {
                        val badge = mBinding.bottomNavigationMenu.getOrCreateBadge(R.id.notification)
                        badge.number = it
                        badge.backgroundColor= resources.getColor(R.color.colorTurnipTextRed)
                        badge.badgeTextColor = resources.getColor(R.color.white)
                        badge.horizontalOffset = dpToPx(6f,baseContext)
                        badge.verticalOffset = dpToPx(4f,baseContext)
                    } else {
                        mBinding.bottomNavigationMenu.removeBadge(R.id.notification)
                    }
                }
        }

        override fun onCancelled(error: DatabaseError) {
            //
        }

    }

    private fun updateUserIdOnMixpanel() {
        AnalyticsApiImpl.setMixpanelUserID(Prefs.getString(Constants.USER_ID))
    }

    private fun updateUserProfileOnMixPanel() {
        val currentLocale: Locale? =
            ConfigurationCompat.getLocales(resources.configuration).get(0)
        val userName: String = Prefs.getString(Constants.PRIMARY_CLUB_NAME)
        val userId = Prefs.getString(Constants.USER_ID)
        val userProperties = mutableMapOf<String, String?>()
        userProperties[Constants.NAME] = userName
        userProperties[Constants.EMAIL] = Prefs.getString(Constants.EMAIL)
        userProperties[Constants.USER_ID] = userId
        userProperties[Constants.LANGUAGE] = currentLocale?.language
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            userProperties[Constants.USER_IP_ADDRESS] = Util.getDeviceIpAddress(
                getSystemService(ConnectivityManager::class.java)
            )
        }
        AnalyticsApiImpl.setMixPanelUserPropertyOnce(userProperties)
    }

    private fun showSyncContactListPage(contactList: ContactListSharingPreference) {
        mBinding.syncContactFragmentView.visibility = View.VISIBLE
        val syncContactListFragment =
            SyncContactListFragment.newInstance(contactList = contactList)
        supportFragmentManager.commitNow(true) {
            add(
                R.id.sync_contact_fragment_view,
                syncContactListFragment,
                SyncContactListFragment.TAG
            )
        }
    }

    override fun showRequestReadContactMandatoryPage() {
        mBinding.syncContactFragmentView.visibility = View.VISIBLE
        val syncContactListFragment =
            SyncContactListFragment.newInstance(contactList = ContactListSharingPreference.MANDATORY)
        supportFragmentManager.commit {
            add(
                R.id.sync_contact_fragment_view,
                syncContactListFragment,
                SyncContactListFragment.TAG
            )
        }
    }

    fun showAddGender() {
        mBinding.syncContactFragmentView.visibility = View.VISIBLE
        val genderFragment =
            GenderSelectionFragment.newInstance(true)

        if (supportFragmentManager.findFragmentByTag(GenderSelectionFragment.TAG) == null) {
            supportFragmentManager.commit {
                add(
                    R.id.sync_contact_fragment_view,
                    genderFragment,
                    GenderSelectionFragment.TAG
                )
            }
        }
    }

    // TODO
    // make this into navgraph and show screens using better logic there.
    // Don't control the logic through HomeActivity for each screen individually.
    override fun showSyncContactBlockerPage() {
        supportFragmentManager.commit {
            replace(
                R.id.sync_contact_fragment_view,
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
            mBinding.syncContactFragmentView.visibility = View.VISIBLE
            supportFragmentManager.commit {
                replace(R.id.sync_contact_fragment_view, FollowUserRecommendationFragment())
            }
        } else {
            showAddBestiesPage()
        }
    }

    override fun showAddBestiesPage() {
        if (UserUtil.shouldShowAddBestie()) {
            mBinding.syncContactFragmentView.visibility = View.VISIBLE
            supportFragmentManager.commit {
                replace(
                    R.id.sync_contact_fragment_view,
                    AddBestiesFragment(),
                    AddBestiesFragment.TAG
                )
            }
        } else {
            showPnPermissionPage()
        }

    }

    fun reloadFeed() {
        fragmentsAdapter = null
        setupViewPager()
    }


    override fun showPnPermissionPage() {
        if (UserUtil.shouldShowPnPermissionPage(this)) {
            mBinding.syncContactFragmentView.visibility = View.VISIBLE
            supportFragmentManager.commit {
                replace(
                    R.id.sync_contact_fragment_view,
                    PNPermissionFragment(),
                    PNPermissionFragment.TAG
                )
            }
        } else {
            showZapIntroductionFragment()
        }
    }

    override fun showZapIntroductionFragment() {
        if (OnboardingUtils.shouldShowZapIntroductionFragment()) {
            mBinding.syncContactFragmentView.visibility = View.VISIBLE
            supportFragmentManager.commit {
                replace(
                    R.id.sync_contact_fragment_view,
                    ZapIntroductionFragment(),
                    ZapIntroductionFragment.TAG
                )
            }
        } else {
            finishAdditionalOnboardingAndRestartApp()
        }
    }

    override fun finishAdditionalOnboardingAndRestartApp() {
        mBinding.syncContactFragmentView.visibility = View.GONE
        val zapIntroFragment: Fragment? = supportFragmentManager.findFragmentByTag( ZapIntroductionFragment.TAG)
        supportFragmentManager.commit(true) {
            zapIntroFragment?.let { remove(it) }
        }
        restartApp()
    }

 /*  fun finishAdditionalOnboardingFlow() {
        sync_contact_fragment_view.visibility = View.GONE
        supportFragmentManager.commit(true) {
            remove(ZapIntroductionFragment())
        }
    }*/

    companion object {
        const val TAG = "HomeActivity"
        const val APP_UPDATE_REQUEST_CODE = 3

        var overrideSelectedTabPosition: HomeActivityAdapter.TabName? = null

        fun getIntent(activity: Activity): Intent {
            val homeIntent = Intent(activity, HomeActivity::class.java)
            homeIntent.data = activity.intent.data
            return homeIntent
        }
    }

    override fun startContactSyncWorker() {
        val workManager = WorkManager.getInstance(this)
        val workRequest =
            ContactSyncWorker.buildRequest(ContactSyncWorker.CONTACT_SYNC_FOR_RECOMMENDATION)
        workManager.enqueue(workRequest)
    }

    fun onGenderAdded() {
        mBinding.syncContactFragmentView.visibility = View.GONE
        val genderFragment: Fragment? = supportFragmentManager.findFragmentByTag( GenderSelectionFragment.TAG)
        supportFragmentManager.commit(true) {
            genderFragment?.let { remove(it) }
        }
        showRecommendationsPage()
    }

}