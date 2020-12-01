package gg.turnip.android.ui.home

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.viewpager2.widget.ViewPager2
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.firebase.dynamiclinks.PendingDynamicLinkData
import com.rooms.impl.TurnipRoomAPI
import com.rooms.network.remote.data.MeData
import com.rooms.network.remote.data.MeResponse
import com.rooms.ui.navcontainer.RoomContainerFragment
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.android.R
import gg.turnip.android.`attribution-partner`.AttributionApiImpl
import gg.turnip.api.StreamerApi
import gg.turnip.auth.helper.activity.SignInActivity
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.App
import gg.turnip.platform.TurnipActivity
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.StreamerNavHostFragment
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.Prefs
import kotlinx.android.synthetic.main.activity_main.*


class HomeActivity : AppCompatActivity(), TurnipActivity {
    private val viewModel: HomeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        AttributionApiImpl().getFirebaseDynamicLink(
            this,
            dynamicLinkSuccessCallback,
            dynamicLinkFailureCallback
        )

        wireObserver()
        bottomNavigationMenu.itemIconTintList = null
        bottomNavigationMenu.setOnNavigationItemSelectedListener {

            when (it.itemId) {
                R.id.navigation_room -> {
                    viewPager.setCurrentItem(0, false)
                    return@setOnNavigationItemSelectedListener true

                }
                R.id.navigation_streamer -> {
                    viewPager.setCurrentItem(1, false)
                    return@setOnNavigationItemSelectedListener true
                }
            }
            false
        }


        viewPager.isUserInputEnabled = false
        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
            }

            override fun onPageSelected(position: Int) {
                var prevMenuItem: MenuItem? = null
                if (prevMenuItem != null) prevMenuItem.isChecked =
                    false else bottomNavigationMenu.menu
                    .getItem(0).isChecked = false
                bottomNavigationMenu.menu.getItem(position).isChecked = true
                prevMenuItem = bottomNavigationMenu.menu.getItem(position)
            }

            override fun onPageScrollStateChanged(state: Int) {}
        })

    }

    override fun onResume() {
        super.onResume()
        if (TurnipPlatformApiImpl.getApp()
                .getAPI(StreamerApi::class.java)?.isStreamerFlow(intent) == true
        ) {
            // ToDo
            // change post delayed implementation with the new updated refreshView() method
            viewPager.postDelayed({ viewPager.currentItem = 1 }, 100)
        }

    }


    override fun toggleBottomNavigationViewVisibility(visibility: Boolean) {
        bottomNavigationMenu.visibility = if (visibility) View.VISIBLE else View.GONE

    }

    private fun wireObserver() {
        viewModel.meResponse.observe(this, Observer {
            onMeDataReceived(it)
        })
    }

    private fun onMeDataReceived(it: StatefulResult<MeResponse>) {
        when (it) {
            is Success<MeResponse> -> {
                saveMeResponse(it.data)
            }
        }
    }

    private fun saveMeResponse(meResponse: MeResponse) {
        storeUserDataToPreference(meResponse.data)
//        refreshView()
    }

    //TODO move to central Prefs Util
    private fun storeUserDataToPreference(userData: MeData) {
        val userId = userData._id ?: ""
        Prefs.putString(Constants.ACCESS_TOKEN, userData.accessToken)
        Prefs.putString(Constants.USER_ID, userId)
        Prefs.putString(Constants.FIRST_NAME, userData.firstName ?: "")
        Prefs.putString(Constants.LAST_NAME, userData.lastName ?: "")
        Prefs.putString(Constants.EMAIL, userData.email ?: "")
        Prefs.putInt(Constants.ROOM_UID, userData.agoraUid ?: 0)
        TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
            ?.setUserId(userId)
        TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)?.setCustomKey(
            Pair(Constants.FIRST_NAME, userData.firstName ?: "")
        )
        TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)?.setCustomKey(
            Pair(Constants.LAST_NAME, userData.lastName ?: "")
        )
        TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)?.setCustomKey(
            Pair(Constants.EMAIL, userData.email ?: "")
        )
    }

//
//    private fun refreshView() {
//        val adapter = HomeActivityAdapter(this)
//        viewPager.adapter = adapter
//        //adapter.notifyDataSetChanged()
//    }


    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        when (viewPager.currentItem) {
            0 -> {
                val streamerFragment =
                    supportFragmentManager.findFragmentByTag("f" + viewPager.currentItem) as RoomContainerFragment
                streamerFragment?.onNewIntent(intent)
            }
            1 -> {
                val streamerFragment =
                    supportFragmentManager.findFragmentByTag("f" + viewPager.currentItem) as StreamerNavHostFragment
                streamerFragment.onNewIntent(intent)
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == SignInActivity.RC_SIGN_IN) {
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
    }

    private fun onFBAccessToken(token: String) {
        viewModel.syncFBAccessToken(token, this)
    }

    private fun onGoogleAccessToken(token: String) {
        viewModel.syncGoogleAccessToken(token, this)
    }

    companion object {
        const val TAG = "HomeActivity"
    }

    private val attributionFirebaseDynamicLinkListener =
        OnSuccessListener<PendingDynamicLinkData> { pendingDynamicLinkData ->
            if (AttributionApiImpl.appContext == null) {
                throw RuntimeException(
                    "You must initialize AttributionApiImpl first before calling startSession()," +
                            " Please call AttributionApiImpl().initialize() in the Application class onCreate."
                )
            }
            var deepLink: Uri? = null
            // Get deep link from result (may be null if no link is found), such as in case of organic install.
            if (pendingDynamicLinkData != null) {

                deepLink = pendingDynamicLinkData.link
                Log.d("DeepLink HOME ACTIVITY", deepLink.toString())

                if (Prefs.getBoolean(Constants.IS_FIRST_TIME_USER)) {
                    AnalyticsApiImpl.trackInstallAttribute(
                        AttributionApiImpl.appContext!!,
                        Constants.INSALL_ATTRIBUTE,
                        deepLink?.getQueryParameter(Constants.UTM_CAMPAIGN) ?: "",
                        deepLink?.getQueryParameter(Constants.UTM_SOURCE) ?: "",
                        deepLink?.getQueryParameter(Constants.UTM_MEDIUM) ?: "",
                        mutableListOf(
                            Property(Constants.DEEP_LINK, deepLink.toString()),
                            Property(Constants.PROVIDER, "firebase")
                        )
                    )
                }
            }
        }


    private val dynamicLinkSuccessCallback =
        OnSuccessListener<PendingDynamicLinkData> { pendingDynamicLinkData ->
            if (pendingDynamicLinkData != null) {
                val deepLink = pendingDynamicLinkData.link
                if (deepLink.toString()
                        .contains(gg.turnip.android.util.Constants.ROOM_DEEP_LINK_HOST)
                ) {

                    val getRoomAPI = App.getAPI(TurnipRoomAPI::class.java)
                    getRoomAPI?.getFirebaseDynamicLickSuccessListener()?.onSuccess(
                        pendingDynamicLinkData
                    )
                } else if (deepLink.toString()
                        .contains(gg.turnip.android.util.Constants.ATTRIBUTION_DEEP_LINK_HOST)
                ) {

                    attributionFirebaseDynamicLinkListener.onSuccess(pendingDynamicLinkData)
                }
            }
            val adapter = HomeActivityAdapter(this)
            viewPager!!.adapter = adapter
        }

    private val dynamicLinkFailureCallback =
        OnFailureListener {
            val adapter = HomeActivityAdapter(this)
            viewPager!!.adapter = adapter
        }
}