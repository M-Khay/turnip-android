package gg.turnip.android.ui.home

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Intent
import android.content.res.Configuration
import android.net.ConnectivityManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.ConfigurationCompat
import androidx.lifecycle.Observer
import androidx.viewpager2.widget.ViewPager2
import com.google.android.gms.tasks.OnCompleteListener
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.firebase.dynamiclinks.PendingDynamicLinkData
import com.google.firebase.messaging.FirebaseMessaging
import com.google.gson.Gson
import com.rooms.impl.TurnipRoomAPI
import com.rooms.network.remote.data.MeData
import com.rooms.network.remote.data.MeResponse
import com.rooms.ui.navcontainer.RoomContainerFragment
import com.rooms.ui.navcontainer.ZapContainerFragment
import com.rooms.ui.signInDialog.SignInDialogFragment
import com.turnipstyle.util.RandomUtils.isInternetAvailable
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.android.R
import gg.turnip.android.`attribution-partner`.AttributionApi
import gg.turnip.android.network.data.EditFeatureResponse
import gg.turnip.android.network.data.SyncFCMTokenRequest
import gg.turnip.android.network.data.UserLocationFromIPResponse
import gg.turnip.android.ui.bottomsheet.WelcomeDialogFragment
import gg.turnip.android.util.Constants.FCM_TOKEN
import gg.turnip.android.util.Constants.USER_DEMO
import gg.turnip.android.util.Constants.ZAP_CLICK_EXPLORE_TAB
import gg.turnip.android.util.Constants.ZAP_CLICK_FRIENDS_TAB
import gg.turnip.android.util.Util
import gg.turnip.api.StreamerApi
import gg.turnip.app.update.AppUpdateApi
import gg.turnip.app.update.DownloadState
import gg.turnip.app.update.UpdateType
import gg.turnip.auth.helper.activity.SignInActivity
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.auth.util.AuthUtils
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.in_app_notification.InAppNotificationApi
import gg.turnip.platform.App
import gg.turnip.platform.TurnipActivity
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.streamer.BuildConfig
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.data.InAppAction
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.ui.streamSetup.gameSelect.FeatureFlags
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Constants.ACTION
import gg.turnip.streamer.utils.Constants.FEATURE_ROOMS
import gg.turnip.streamer.utils.Constants.FEATURE_STREAMER
import gg.turnip.streamer.utils.Constants.FEATURE_ZAPS
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.Prefs
import kotlinx.android.synthetic.main.activity_main.*
import kotlinx.android.synthetic.main.login_zap_feed_view.*
import okhttp3.ResponseBody
import org.json.JSONObject
import java.util.*
import kotlin.collections.set


class HomeActivity : AppCompatActivity(), TurnipActivity {
    private val viewModel: HomeViewModel by viewModels()
    private val streamerSharedViewModel: StreamerSharedViewModel by viewModels()
    private var appUpdateType: UpdateType = UpdateType.APP_STORE
    private var firebaseToken: String? = null
    private var fragmentsAdapter: HomeActivityAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        TurnipPlatformApiImpl.getApp().getAPI(AttributionApi::class.java)?.getFirebaseDynamicLink(
            this,
            dynamicLinkSuccessCallback,
            dynamicLinkFailureCallback
        )
        bottomNavigationMenu.itemIconTintList = null
        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                when (position) {
                    0 -> bottomNavigationMenu.selectedItemId = R.id.navigation_zap
                    1 -> bottomNavigationMenu.selectedItemId = R.id.explore_zap
                }
            }
        })
        bottomNavigationMenu.setOnNavigationItemSelectedListener {
            when (it.itemId) {
                R.id.navigation_zap -> {
                    viewPager.setCurrentItem(0, false)
                    //trackClickZapFriendsFeed()
                    return@setOnNavigationItemSelectedListener true
                }
                R.id.explore_zap -> {
                    //trackClickZapExploreFeed()
                    viewPager.setCurrentItem(1, false)
                    return@setOnNavigationItemSelectedListener true
                }
                R.id.notification -> {
                    bottomNavigationMenu.menu.findItem(R.id.notification).icon =
                        resources.getDrawable(R.drawable.bottom_navigation_notification_icon_inactive)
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
        if (AuthUtils.isUserTokenPresent() && isInternetAvailable(this)) {
            updateUserIdOnMixpanel()
            viewModel.getMeData(AuthUtils.getAccessToken(), this)
        }
        setupView()
        viewModel.getUserLocationUsingIPService(this)
    }

    private fun setupView() {
        if (!AuthUtils.isUserLoggedIn()) {
            loginZapsFeedView.visibility = View.VISIBLE
        }
        setupTabs()
    }

    // TODO
    // move these values on Remote Config or behind an API call,
    // so to handle logout state and how tabs should look for particular user.
    private fun setupTabs() {
        // For Zap's alpha release just make two zap tab's visible in logout state.
        bottomNavigationMenu.menu.findItem(R.id.navigation_zap).isVisible = true
        bottomNavigationMenu.menu.findItem(R.id.explore_zap).isVisible = true
        bottomNavigationMenu.menu.findItem(R.id.notification).isVisible = true
        bottomNavigationMenu.menu.findItem(R.id.navigation_room).isVisible = false
        bottomNavigationMenu.menu.findItem(R.id.navigation_streamer).isVisible = false
        if (AuthPrefsUtil.isUserTokenPresent().not()) {
            bottomNavigationMenu.background =
                resources.getDrawable(R.drawable.background_bottomnav_menu_logedout_state)
        }
    }

    private fun setupBottomNavigationNotificaitonIcon() {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.fetchNotificationsCount(
                AuthPrefsUtil.getPrimaryClubId(),
                AuthPrefsUtil.getUserId()
            ) { snapshot ->
                if (snapshot.isSuccessful) {
                    snapshot.result?.getValue(Int::class.java)?.let {
                        if (it > 0) {
                            bottomNavigationMenu.menu.findItem(R.id.notification).icon =
                                resources.getDrawable(R.drawable.bottom_navigation_notification_icon_active)
                        } else {
                            bottomNavigationMenu.menu.findItem(R.id.notification).icon =
                                resources.getDrawable(R.drawable.bottom_navigation_notification_icon_inactive)
                        }
                    }
                }
            }
    }

    private fun updateTabsVisibility() {
        if (Prefs.getBoolean(FEATURE_ZAPS).not()) {
            bottomNavigationMenu.menu.findItem(R.id.navigation_zap).isVisible = false
            bottomNavigationMenu.menu.findItem(R.id.explore_zap).isVisible = false
            bottomNavigationMenu.menu.findItem(R.id.notification).isVisible = false
            bottomNavigationMenu.selectedItemId = R.id.navigation_streamer
        } else {
            bottomNavigationMenu.menu.findItem(R.id.navigation_zap).isVisible = true
            bottomNavigationMenu.menu.findItem(R.id.explore_zap).isVisible = true
            bottomNavigationMenu.menu.findItem(R.id.notification).isVisible = true
        }
        bottomNavigationMenu.menu.findItem(R.id.navigation_room).isVisible =
            Prefs.getBoolean(FEATURE_ROOMS)
        bottomNavigationMenu.menu.findItem(R.id.navigation_streamer).isVisible =
            Prefs.getBoolean(FEATURE_STREAMER)
        if (AuthPrefsUtil.isUserTokenPresent()) {
            bottomNavigationMenu.background =
                resources.getDrawable(R.drawable.background_bottom_navigation_view)
        }
    }

    private fun trackClickZapFriendsFeed() {
        val properties = listOf(
            Property("profile", AuthPrefsUtil.getProfileId()),
            Property("user", AuthPrefsUtil.getUserId()),
        )
        val mixPanelTrackerProperties = JSONObject()
        mixPanelTrackerProperties.put("profile", AuthPrefsUtil.getProfileId())
        mixPanelTrackerProperties.put("user", AuthPrefsUtil.getUserId())
        AnalyticsApiImpl.trackOnFirebase(applicationContext, ZAP_CLICK_FRIENDS_TAB, properties)
        AnalyticsApiImpl.trackOnMixpanel(ZAP_CLICK_FRIENDS_TAB, mixPanelTrackerProperties)
    }

    private fun trackClickZapExploreFeed() {
        val properties = listOf<Property>(
            Property("profile", AuthPrefsUtil.getProfileId()),
            Property("user", AuthPrefsUtil.getUserId()),

            )
        val mixPanelTrackerProperties = JSONObject()
        mixPanelTrackerProperties.put("profile", AuthPrefsUtil.getProfileId())
        mixPanelTrackerProperties.put("user", AuthPrefsUtil.getUserId())
        AnalyticsApiImpl.trackOnFirebase(applicationContext, ZAP_CLICK_EXPLORE_TAB, properties)
        AnalyticsApiImpl.trackOnMixpanel(ZAP_CLICK_EXPLORE_TAB, mixPanelTrackerProperties)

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
                    applicationContext.contentResolver,
                    Settings.Secure.ANDROID_ID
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
        showAudioIssueNudge()
        checkForUpdate()
    }

    private fun showAudioIssueNudge() {
//        val showAudioIssueCoachmark =
//            Coachmark.shouldShowCoachmark(Coachmark.COACHMARK_1_AUDIO_ISSUES)
//
//        if (showAudioIssueCoachmark) {
//            val audioIssueCoachmark by balloon(AudioIssueCoachmark::class)
//            val cross: ImageView? = audioIssueCoachmark.getContentView().findViewById(R.id.cross)
//            cross?.setOnClickListener { audioIssueCoachmark.dismiss() }
//            audioIssueCoachmark.showAlignBottom(bottomNavigationMenu[0])
//        }
    }

    private fun setUpInAppHeaderNotificationView() {
        val fragmentTransaction = supportFragmentManager.beginTransaction()
        val inAppHeaderNotificationFragment =
            App.getAPI(InAppNotificationApi::class.java)?.getInAppHeaderNotificationFragment()

        inAppHeaderNotificationFragment?.let {
            if (inAppHeaderNotificationFragment.isAdded.not()) {
                fragmentTransaction.replace(
                    R.id.in_app_header_notification_container,
                    it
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
                    R.id.in_app_floating_notification_container,
                    it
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
        viewModel.userLocationServiceResponse.observe(this) { state ->
            when (state) {
                is Success<UserLocationFromIPResponse> -> {
                    Log.d("Fetched DAta", state.data.toString())
                    logUserLocationOnFirebase(state.data,state.data.message)
                }
                is Failed -> {
                    logUserLocationOnFirebase(null,state.exception?.message?:"No error message found")
                }
            }
        }
        viewModel.meResponse.observe(this, Observer {
            onMeDataReceived(it)
        })

        // To update firebase token whe you login to the app from Rooms home Page
        viewModel.meDataSaved.observe(this, Observer {
            syncFirebaseToken()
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
                    updateViewsAfterMeDataReceived()
                }
                is Failed -> {
                }
            }
        })
    }

    private fun logUserLocationOnFirebase(userLocationFromIPResponse: UserLocationFromIPResponse?,errorMessage: String) {
        val deviceIp = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Util.getDeviceIpAddress(
                getSystemService(ConnectivityManager::class.java)
            ) ?: "NA"
        } else { "NA" }
        val properties =
            if (userLocationFromIPResponse!=null && userLocationFromIPResponse.status == "success") {
                listOf(
                    Property("city", userLocationFromIPResponse.city),
                    Property("region", userLocationFromIPResponse.region),
                    Property("continent", userLocationFromIPResponse.continent),
                    Property("cc", userLocationFromIPResponse.countryCode),
                    Property("ip", userLocationFromIPResponse.query),
                    Property("proxy", userLocationFromIPResponse.proxy),
                    Property("asn", userLocationFromIPResponse.asname),
                    Property("client_ip", deviceIp),
                    Property("user_Id",AuthPrefsUtil.getUserId())
                )
            } else {
                listOf(
                    Property("client_ip", deviceIp),
                    Property("api_err", userLocationFromIPResponse?.message?:errorMessage)
                )
            }
        AnalyticsApiImpl.trackOnFirebase(applicationContext, USER_DEMO, properties)
    }

    private fun updateViewsAfterMeDataReceived() {
        if (AuthUtils.isUserLoggedIn()) {
            loginZapsFeedView.visibility = View.GONE
        }
        setupBottomNavigationNotificaitonIcon()
        updateTabsVisibility()
    }

    private fun onMeDataReceived(it: StatefulResult<MeResponse>) {
        when (it) {
            is Success<MeResponse> -> {
                hideShowLoader(false)
                saveMeResponse(it.data)
                App.getAPI(TurnipRoomAPI::class.java)?.onLoginStateChanged()
                App.getAPI(StreamerApi::class.java)?.onLoginStateChanged()
                updateUserIdOnMixpanel()
                updateUserProfileOnMixPanel()
                viewModel.updateZapEnabled(this)
            }
            is Failed -> {
                hideShowLoader(false)
            }
            else -> {}
        }
    }

    private fun updateUserIdOnMixpanel() {
        AnalyticsApiImpl.setMixpanelUserID(Prefs.getString(Constants.USER_ID))
    }

    private fun updateUserProfileOnMixPanel() {
        val currentLocale: Locale? = ConfigurationCompat.getLocales(resources.configuration).get(0)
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

    private fun saveMeResponse(meResponse: MeResponse) {
        storeUserDataToPreference(meResponse.data)
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.loginWithFirebaseApp(meResponse.data.firebaseToken)
        Prefs.putString(
            Constants.STREAMING_ACCOUNTS,
            Gson().toJson(meResponse.data.streamingAccounts)
        )
    }

    private fun storeUserDataToPreference(userData: MeData) {
        val userId = userData._id ?: ""
        Prefs.putString(Constants.ACCESS_TOKEN, userData.accessToken)
        Prefs.putString(Constants.USER_ID, userId)
        Prefs.putString(Constants.FIRST_NAME, userData.firstName ?: "")
        Prefs.putString(Constants.LAST_NAME, userData.lastName ?: "")
        Prefs.putString(Constants.USER_NAME, (userData.firstName + " " + userData.lastName))
        Prefs.putString(Constants.PROFILE_PIC, userData.profilePicUrl ?: "")
        Prefs.putString(Constants.EMAIL, userData.email ?: "")
        Prefs.putBoolean(Constants.NEW_USER, userData.newUser)
        Prefs.putString(Constants.FIREBASE_AUTH, userData.firebaseToken)
        storeKYCData(userData)
        saveFeatureFlags(userData.featureFlags)
        AuthPrefsUtil.saveClubsList(userData.clubs)
        // by default use first club in list as primary club.
        if (AuthPrefsUtil.getPrimaryClubId().isEmpty()) {
            AuthPrefsUtil.savePrimaryClub(userData.clubs[0])
            TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                ?.setUserId(userId)
            TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                ?.setCustomKey(
                    Pair(Constants.FIRST_NAME, userData.firstName ?: "")
                )
            TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                ?.setCustomKey(
                    Pair(Constants.LAST_NAME, userData.lastName ?: "")
                )
            TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                ?.setCustomKey(
                    Pair(Constants.EMAIL, userData.email ?: "")
                )

            viewModel.updateOnMeDataSaved(true)
        }
    }

    private fun saveFeatureFlags(featureFlags: FeatureFlags?) {
        Prefs.putBoolean(
            Constants.FEATURE_REGISTRATION,
            featureFlags?.registration ?: false
        )
        Prefs.putBoolean(
            FEATURE_ZAPS,
            featureFlags?.zaps ?: false
        )
        Prefs.putBoolean(
            FEATURE_ROOMS,
            featureFlags?.rooms ?: false
        )
        Prefs.putBoolean(
            FEATURE_STREAMER,
            featureFlags?.streams ?: false
        )
    }

    private fun storeKYCData(userData: MeData) {
        try {
            Prefs.putString(Constants.KYC_STATUS, userData.kycStatus ?: "")
            val kycDetails = Gson().toJson(userData.kycDetails)
            Prefs.putString(Constants.KYC_DETAILS, kycDetails)
        } catch (e: Exception) {
            Log.e(TAG, "storeKYCData: ", e)
        }
    }

    @SuppressLint("MissingSuperCall")
    override fun onNewIntent(intent: Intent?) {
        val action: String? = intent?.getStringExtra(ACTION)
        action.let {
            when (it) {
                InAppAction.OPEN_ROOM.action -> {
                    if (bottomNavigationMenu.selectedItemId != R.id.navigation_room) {
                        bottomNavigationMenu.selectedItemId = R.id.navigation_room
                    }

                    supportFragmentManager.findFragmentByTag("f" + viewPager.currentItem)
                        ?.run {
                            (this as? RoomContainerFragment)?.onNewIntent(intent)
                        }
                }
                InAppAction.OPEN_ZAP.action, InAppAction.OPEN_PROFILE.action -> {
                    if (bottomNavigationMenu.selectedItemId != R.id.navigation_zap) {
                        bottomNavigationMenu.selectedItemId = R.id.navigation_zap
                    }

                    supportFragmentManager.findFragmentByTag("f" + viewPager.currentItem)
                        ?.run {
                            (this as? ZapContainerFragment)?.onNewIntent(intent)
                        }
                }
                else -> {}
            }
        }
        super.onNewIntent(intent)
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
                .getAPI<AppUpdateApi>(AppUpdateApi::class.java)
                ?.handleUpdateResponse(
                    this,
                    APP_UPDATE_REQUEST_CODE,
                    resultCode,
                    inAppUpdateCallback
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
        viewModel.syncFBAccessToken(token, this)
    }

    private fun onGoogleAccessToken(token: String) {
        hideShowLoader(true)
        viewModel.syncGoogleAccessToken(token, this)
    }


    companion object {
        const val TAG = "HomeActivity"
        const val APP_UPDATE_REQUEST_CODE = 3
    }

    private val dynamicLinkSuccessCallback =
        OnSuccessListener<PendingDynamicLinkData?> {
            startApp(true, it)
        }

    private val dynamicLinkFailureCallback =
        OnFailureListener {
            startApp(false, null)
        }

    private fun startApp(
        showBottomSheet: Boolean,
        pendingDynamicLinkData: PendingDynamicLinkData?
    ) {
        if (showBottomSheet && Prefs.getBoolean(Constants.IS_FIRST_TIME_USER) && resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT) {
            // TODO uncomment this in development.
            // showWelcomeBottomSheet()
        }
        Prefs.putBoolean(Constants.IS_FIRST_TIME_USER, false)
        fragmentsAdapter = HomeActivityAdapter(this)
        viewPager.adapter = fragmentsAdapter
        viewPager.isUserInputEnabled = false
        wireObserver()
        wireListener()
    }

    private fun wireListener() {
        btnSignup.setOnClickListener {
            initiateLogin(false)
        }
        ivProfile.setOnClickListener {
            initiateLogin(false)
        }
    }

    private fun showWelcomeBottomSheet() {
        WelcomeDialogFragment().show(supportFragmentManager, WelcomeDialogFragment().tag)
    }

    private fun initiateLogin(isLoggingIn: Boolean) {
        val loginDialog = SignInDialogFragment.newInstance(isLoggingIn)
        loginDialog.show(supportFragmentManager, "login_fragment")
    }

    fun checkForUpdate() {
        if (!BuildConfig.DEBUG && (!updateChecked || appUpdateType == UpdateType.BLOCKING)) {
            TurnipPlatformApiImpl.getApp()
                .getAPI<AppUpdateApi>(AppUpdateApi::class.java)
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
                .setMessage("Turnip just downloaded an update.")
                .setPositiveButton(
                    "Reload"
                ) { dialog, which ->
                    TurnipPlatformApiImpl.getApp()
                        .getAPI<AppUpdateApi>(AppUpdateApi::class.java)?.run {
                            restartApp()
                            unRegisterFlexibleUpdateListener()
                        }
                } // A null listener allows the button to dismiss the dialog and take no further action.
                .setNegativeButton(android.R.string.no, null)
                .create()
                .show()
        }
    }


}