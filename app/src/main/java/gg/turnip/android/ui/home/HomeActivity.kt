package gg.turnip.android.ui.home

import android.content.Intent
import android.net.Uri
import kotlinx.android.synthetic.main.activity_main.*
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.google.android.gms.tasks.OnSuccessListener
import com.google.firebase.dynamiclinks.PendingDynamicLinkData
import com.rooms.impl.TurnipRoomAPI
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.android.R
import gg.turnip.android.`attribution-partner`.AttributionApiImpl
import gg.turnip.platform.App
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.StreamerNavHostFragment
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.Prefs

class HomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)


        AttributionApiImpl().getFirebaseDynamicLink(this, dynamicLinkCallback)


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

    }


    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        val streamerFragment = supportFragmentManager.fragments[1] as StreamerNavHostFragment
        streamerFragment.onNewIntent(intent)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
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


    private val dynamicLinkCallback =
        OnSuccessListener<PendingDynamicLinkData> { pendingDynamicLinkData ->

            if (pendingDynamicLinkData != null) {
                val deepLink = pendingDynamicLinkData.link
                if (deepLink.toString().contains(gg.turnip.android.util.Constants.ROOM_DEEP_LINK_HOST)) {

                    val roomInviteDynamicLinkListener = App.getAPI(TurnipRoomAPI::class.java)
                    roomInviteDynamicLinkListener?.getFirebaseDynamicLickSuccessListener()?.onSuccess(pendingDynamicLinkData)
                } else if (deepLink.toString().contains(gg.turnip.android.util.Constants.ATTRIBUTION_DEEP_LINK_HOST)) {

                    attributionFirebaseDynamicLinkListener.onSuccess(pendingDynamicLinkData)
                }
            }

            val adapter = HomeActivityAdapter(this)
            viewPager!!.adapter = adapter
        }
}