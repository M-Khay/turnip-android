package gg.turnip.android.ui.home

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.ConnectivityManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import androidx.activity.viewModels
import androidx.core.content.res.ResourcesCompat
import androidx.core.os.ConfigurationCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import androidx.fragment.app.commitNow
import androidx.lifecycle.Observer
import androidx.viewpager2.widget.ViewPager2
import androidx.work.WorkManager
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
import com.turnipstyle.UiUtil.dpToPx
import com.turnipstyle.util.RandomUtils.getUniqueDeviceId
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.android.ContactSyncWorker
import gg.turnip.android.R
import gg.turnip.android.application.TurnipApplication
import gg.turnip.android.attributionpartner.AttributionApi
import gg.turnip.android.network.data.EditFeatureResponse
import gg.turnip.android.network.data.SyncFCMTokenRequest
import gg.turnip.android.ui.BaseLoginActivity
import gg.turnip.android.ui.onBoarding.PNPermissionFragment
import gg.turnip.android.ui.onBoarding.SyncContactListFragment
import gg.turnip.android.ui.onBoarding.UserOnBoardingActivity
import gg.turnip.android.ui.onBoarding.ZapIntroductionFragment
import gg.turnip.android.ui.onBoarding.add_bestie.AddBestiesFragment
import gg.turnip.android.ui.onBoarding.dialogbox.MandatorySyncContactsFragment
import gg.turnip.android.ui.onBoarding.followrecommendation.FollowUserRecommendationFragment
import gg.turnip.android.util.Constants.FCM_TOKEN
import gg.turnip.android.util.Constants.INITIATED_AT
import gg.turnip.android.util.OnboardingUtils
import gg.turnip.android.util.Util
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
import kotlinx.android.synthetic.main.activity_main.*
import kotlinx.android.synthetic.main.login_zap_feed_view.*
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
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        initAppsFlyer()
        TurnipPlatformApiImpl.getApp().getAPI(AttributionApi::class.java)?.getFirebaseDynamicLink(
            this, dynamicLinkSuccessCallback, dynamicLinkFailureCallback
        )
        bottomNavigationMenu.itemIconTintList = null
        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                when (position) {
                    0 -> bottomNavigationMenu.selectedItemId = R.id.navigation_zap
                    1 -> bottomNavigationMenu.selectedItemId = R.id.explore_zap
                    2 -> bottomNavigationMenu.selectedItemId = R.id.notification
                    3 -> bottomNavigationMenu.selectedItemId = R.id.navigation_room
                    4 -> bottomNavigationMenu.selectedItemId = R.id.navigation_streamer
                }
            }
        })
        bottomNavigationMenu.setOnNavigationItemSelectedListener {
            when (it.itemId) {
                R.id.navigation_zap -> {
                    if (viewPager.currentItem == 0) {
                        fragmentsAdapter?.refreshPageOnSameTabClick(HomeActivityAdapter.TabName.ZAP_FRIEND_FEED)
                    }
                    viewPager.setCurrentItem(0, false)
                    return@setOnNavigationItemSelectedListener true
                }
                R.id.explore_zap -> {
                    if (viewPager.currentItem == 1) {
                        fragmentsAdapter?.refreshPageOnSameTabClick(HomeActivityAdapter.TabName.ZAP_EXPLORE_FEED)
                    }
                    viewPager.setCurrentItem(1, false)
                    return@setOnNavigationItemSelectedListener true
                }
                R.id.notification -> {
                    bottomNavigationMenu.menu.findItem(R.id.notification).icon =
                        ResourcesCompat.getDrawable(
                            resources,
                            R.drawable.bottom_navigation_notification_read_selector,
                            null
                        )
                    viewPager.setCurrentItem(2, false)
                    return@setOnNavigationItemSelectedListener true
                }
                R.id.navigation_room -> {
                    viewPager.setCurrentItem(3, false)
                    return@setOnNavigationItemSelectedListener true

                }
                R.id.navigation_streamer -> {
                    viewPager.setCurrentItem(4, false)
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

        AppsFlyerLib.getInstance().subscribeForDeepLink(DeepLinkListener { deepLinkResult ->
            val dlStatus = deepLinkResult.status
            if (dlStatus == DeepLinkResult.Status.FOUND) {
                android.util.Log.d(TurnipApplication.TAG, "Deep link found")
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
            val deepLinkObj = deepLinkResult.deepLink
            try {
                android.util.Log.d(TurnipApplication.TAG, "The DeepLink data is: $deepLinkObj")
            } catch (e: Exception) {
                android.util.Log.d(TurnipApplication.TAG, "DeepLink data came back null")
                return@DeepLinkListener
            }
            // An example for using is_deferred
            if (deepLinkObj.isDeferred!!) {
                android.util.Log.d(TurnipApplication.TAG, "This is a deferred deep link")
            } else {
                android.util.Log.d(TurnipApplication.TAG, "This is a direct deep link")
            }
            // An example for getting deep_link_value
            var fruitName: String? = ""
            try {
                fruitName = deepLinkObj.deepLinkValue
                var referrerId: String? = ""
                val dlData = deepLinkObj.clickEvent

                // ** Next if statement is optional **
                // Our sample app's user-invite carries the referrerID in deep_link_sub2
                // See the user-invite section in FruitActivity.java
                if (dlData.has("deep_link_sub2")) {
                    referrerId = deepLinkObj.getStringValue("deep_link_sub2")
                    android.util.Log.d(TurnipApplication.TAG, "The referrerID is: $referrerId")
                } else {
                    android.util.Log.d(TurnipApplication.TAG, "deep_link_sub2/Referrer ID not found")
                }
                if (fruitName == null || fruitName == "") {
                    android.util.Log.d(TurnipApplication.TAG, "deep_link_value returned null")
                    fruitName = deepLinkObj.getStringValue("fruit_name")
                    if (fruitName == null || fruitName == "") {
                        android.util.Log.d(TurnipApplication.TAG, "could not find fruit name")
                        return@DeepLinkListener
                    }
                    android.util.Log.d(
                        TurnipApplication.TAG,
                        "fruit_name is $fruitName. This is an old link"
                    )
                }
                android.util.Log.d(
                    TurnipApplication.TAG,
                    "The DeepLink will route to: $fruitName"
                )
            } catch (e: Exception) {
                android.util.Log.d(TurnipApplication.TAG, "There's been an error: $e")
                return@DeepLinkListener
            }
        })

    }

    private fun initAppsFlyer() {
        val appsflyer = AppsFlyerLib.getInstance()
        // Make sure you remove the following line when building to production
        // Make sure you remove the following line when building to production
        appsflyer.setDebugLog(true)
        appsflyer.setMinTimeBetweenSessions(0)
        //set the OneLink template id for share invite links
        //set the OneLink template id for share invite links

        appsflyer.subscribeForDeepLink {
            Log.d(TAG, "initAppsFlyer: ${it.status} ${it.deepLink}")
        }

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
        bottomNavigationMenu.menu.findItem(R.id.navigation_zap).isVisible = false
        bottomNavigationMenu.menu.findItem(R.id.explore_zap).isVisible = false
        bottomNavigationMenu.menu.findItem(R.id.notification).isVisible = false
        bottomNavigationMenu.menu.findItem(R.id.navigation_room).isVisible = true
        bottomNavigationMenu.menu.findItem(R.id.navigation_streamer).isVisible = true
        bottomNavigationMenu.selectedItemId = R.id.navigation_room
        if (AuthPrefsUtil.isUserTokenPresent().not()) {
            bottomNavigationMenu.background =
                resources.getDrawable(R.drawable.background_bottomnav_menu_logedout_state)
        }
    }

    private fun setupViewPager() {
        if (fragmentsAdapter == null) {
            fragmentsAdapter = HomeActivityAdapter(this)
            viewPager.adapter = fragmentsAdapter
            viewPager.isUserInputEnabled = false
        }
    }

    private fun updateTabsVisibility() {
        setupViewPager()
        val hasStreamAccess = Prefs.getBoolean(FEATURE_STREAMER)
        bottomNavigationMenu.menu.findItem(R.id.navigation_streamer).isVisible = hasStreamAccess
        if (hasStreamAccess) {
            bottomNavigationMenu.selectedItemId = R.id.navigation_streamer
        }
        val hasRoomAccess = Prefs.getBoolean(FEATURE_ROOMS)
        bottomNavigationMenu.menu.findItem(R.id.navigation_room).isVisible = hasRoomAccess
        if (hasRoomAccess) {
            bottomNavigationMenu.selectedItemId = R.id.navigation_room
        }
        if (Prefs.getBoolean(FEATURE_ZAPS).not()) {
            bottomNavigationMenu.menu.findItem(R.id.navigation_zap).isVisible = false
            bottomNavigationMenu.menu.findItem(R.id.explore_zap).isVisible = false
            bottomNavigationMenu.menu.findItem(R.id.notification).isVisible = false
            bottomNavigationMenu.selectedItemId = R.id.navigation_room
        } else {
            bottomNavigationMenu.menu.findItem(R.id.navigation_zap).isVisible = true
            bottomNavigationMenu.menu.findItem(R.id.explore_zap).isVisible = true
            bottomNavigationMenu.menu.findItem(R.id.notification).isVisible = true
            bottomNavigationMenu.selectedItemId = R.id.navigation_zap
        }
        if (AuthPrefsUtil.isUserTokenPresent()) {
            bottomNavigationMenu.background =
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
                    viewPager.setCurrentItem(tabName.value, false)
                }
            }
            HomeActivityAdapter.TabName.ROOM -> {
                if (UserUtil.hasRoomFeatureFlagEnabled()) {
                    viewPager.setCurrentItem(tabName.value, false)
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
        bottomNavigationMenu.visibility = if (visibility) View.VISIBLE else View.GONE
    }

    override fun switchBottomNaviationTab(tabNumber: Int) {
        viewPager.setCurrentItem(tabNumber, false)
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
            loginZapsFeedView.visibility = View.GONE
        } else {
            loginZapsFeedView.visibility = View.VISIBLE
        }
        updateTabsVisibility()
        // if contact list is not synced yet.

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
                    startAdditionalOnboarding()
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

    fun showMandatoryRequestContactPermission(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (PermissionHelper.shouldAskPermission() && !PermissionHelper.hasPermissionsGranted(
                    this, listOf(Manifest.permission.READ_CONTACTS)
                )
            ) {
                showSyncContactListPage(ContactListSharingPreference.MANDATORY)
                return true
            }
        }
        return false
    }


    private fun startAdditionalOnboarding() {
        // if app has restarted atleast once then this additional onboarding is never required.
        if (hasAppRestartedAtleastOnce.not())
            syncContactsIfRequired(UserUtil.getUserContactListSharingPreference())

        /*  if (UserUtil.hasZapFeatureFlagEnabled().not()) {
              // if user does not have zap feature enable,
              // no further action required.
              return
          }
          // don't show if share contact screen is visible
          if (UserUtil.shouldShowRecommendation() && OnboardingUtils.isShowingContactSyncPage(
                  supportFragmentManager
              ).not()
          ) {
              showRecommendationsPage()
              return
          }

          if (UserUtil.shouldShowAddBestie() && OnboardingUtils.isShowingContactSyncPage(
                  supportFragmentManager
              ).not()
          ) {
              showAddBestiesPage()
              return
          }
          if (OnboardingUtils.shouldShowPnPermissionPage(this) && OnboardingUtils.isShowingContactSyncPage(
                  supportFragmentManager
              ).not()
          ) {
              showPnPermissionPage()
              return
          }

          if (OnboardingUtils.shouldShowZapIntroductionFragment() && OnboardingUtils.isShowingContactSyncPage(
                  supportFragmentManager
              ).not()
          ) {
              showZapIntroductionFragment()
              return
          }*/

    }

    @SuppressLint("MissingSuperCall")
    override fun onNewIntent(intent: Intent?) {
        setIntent(intent)
        val action: String? = intent?.getStringExtra(ACTION)
        action.let {
            if (intent?.getStringExtra(INITIATED_AT) == "PN") {
                logPNReceived(action, intent)
            }
            when (it) {
                InAppAction.OPEN_ROOM.action -> {
                    if (UserUtil.hasRoomFeatureFlagEnabled()) {
                        if (bottomNavigationMenu.selectedItemId != R.id.navigation_room) {
                            bottomNavigationMenu.selectedItemId = R.id.navigation_room
                        }

                        supportFragmentManager.findFragmentByTag("f" + viewPager.currentItem)
                            ?.run {
                                (this as? RoomContainerFragment)?.onNewIntent(intent)
                            }
                    } else {
                        //do nothing
                    }
                }

                InAppAction.OPEN_ZAP.action, InAppAction.OPEN_PROFILE.action, InAppAction.FOLLOW_REQUEST.action -> {
                    if (UserUtil.hasZapFeatureFlagEnabled()) {
                        if (bottomNavigationMenu.selectedItemId != R.id.navigation_zap) {
                            bottomNavigationMenu.selectedItemId = R.id.navigation_zap
                        }
                        supportFragmentManager.findFragmentByTag("f" + viewPager.currentItem)
                            ?.run {
                                (this as? ZapContainerFragment)?.onNewIntent(intent)
                            }
                    } else {
                        //do nothing
                    }

                }
                else -> {
                    when (viewPager.currentItem) {
                        3 -> {
                            supportFragmentManager.findFragmentByTag("f" + viewPager.currentItem)
                                ?.run {
                                    this as RoomContainerFragment
                                    onNewIntent(intent)
                                }
                        }
                        4 -> {
                            supportFragmentManager.findFragmentByTag("f" + viewPager.currentItem)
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
        homeProgressBar.visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun onFBAccessToken(token: String) {
        hideShowLoader(true)
//        viewModel.syncFBAccessToken(token, this)
    }

    private fun onGoogleAccessToken(token: String) {
        hideShowLoader(true)
//        viewModel.syncGoogleAccessToken(token, this)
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
        btnSignup.setOnClickListener {
            initiateLogin(false)
        }
        ivProfile.setOnClickListener {
            initiateLogin(false)
        }

        sync_contact_fragment_view.setOnClickListener {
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
                        val badge = bottomNavigationMenu.getOrCreateBadge(R.id.notification)
                        badge.number = it
                        badge.backgroundColor= resources.getColor(R.color.colorTurnipTextRed)
                        badge.badgeTextColor = resources.getColor(R.color.white)
                        badge.horizontalOffset = dpToPx(6f,baseContext)
                        badge.verticalOffset = dpToPx(4f,baseContext)
                    } else {
                        bottomNavigationMenu.removeBadge(R.id.notification)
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
        sync_contact_fragment_view.visibility = View.VISIBLE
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
        sync_contact_fragment_view.visibility = View.VISIBLE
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
            sync_contact_fragment_view.visibility = View.VISIBLE
            supportFragmentManager.commit {
                replace(R.id.sync_contact_fragment_view, FollowUserRecommendationFragment())
            }
        } else {
            showAddBestiesPage()
        }
    }

    override fun showAddBestiesPage() {
        if (UserUtil.shouldShowAddBestie()) {
            sync_contact_fragment_view.visibility = View.VISIBLE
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


    override fun showPnPermissionPage() {
        if (UserUtil.shouldShowPnPermissionPage(this)) {
            sync_contact_fragment_view.visibility = View.VISIBLE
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
            sync_contact_fragment_view.visibility = View.VISIBLE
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
        sync_contact_fragment_view.visibility = View.GONE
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


}