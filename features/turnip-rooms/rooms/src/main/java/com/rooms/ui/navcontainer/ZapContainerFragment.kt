package com.rooms.ui.navcontainer

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.rooms_ui.R
import com.rooms.network.data.zap.ZapDetails
import com.rooms.network.data.zap.upload.ZapUploadStateResponse
import com.rooms.ui.zap.BaseZapFragment
import com.rooms.ui.zap.BaseZapFragment.Companion.WORKER_TAG
import com.rooms.ui.zap.home.HomeAllZapListFragment
import com.rooms.ui.zap.home.HomeZapSharedViewModel
import com.rooms.ui.zap.home.UploadStatus
import com.turnipstyle.util.RandomUtils
import gg.turnip.platform.TurnipActivity
import gg.turnip.streamer.data.InAppAction
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Constants
import kotlinx.android.synthetic.main.fragment_zap_container.*

class ZapContainerFragment(val feedType: ZapFeedType?, val startDestination: StartDestination) : Fragment() {

    private var navController: NavController? = null
    var navHostFragment: NavHostFragment? = null
    val homeZapSharedViewModel: HomeZapSharedViewModel by viewModels(ownerProducer = {requireActivity()})

    constructor() : this(ZapFeedType.HOME, StartDestination.DEFAULT)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_zap_container, container, false)
        navHostFragment =
            childFragmentManager.findFragmentById(R.id.zap_nav_host_container) as NavHostFragment
        val navInflater = navHostFragment?.navController?.navInflater
        val navGraph = navInflater?.inflate(R.navigation.zap_container_nav_graph).also {
            it?.setStartDestination(R.id.homeAllZapListFragment)
        }

        when (startDestination) {
            StartDestination.DEFAULT -> {
                navGraph?.setStartDestination(R.id.homeAllZapListFragment)
            }
            StartDestination.NOTIFICATION -> {
                navGraph?.setStartDestination(R.id.inAppNotifications)

            }
        }
        navController = navHostFragment?.navController
        navController?.setGraph(navGraph!!, null)
        wireNavControllerListener(navController)
        return view
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onNewIntent(requireActivity().intent)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
    }

    fun onNewIntent(intent: Intent?) {
        // only consume push notification newIntent() call from HomeActivity when its the first tab here when FeedType == Home.
        // since both explore and home use the same ZapContainerFragment, push notification newIntent is consumed at two places otherwise.
        if (feedType == ZapFeedType.HOME) {
            val action = intent?.getStringExtra(Constants.ACTION)
            if (action == InAppAction.OPEN_PROFILE.action || action == InAppAction.FOLLOW_REQUEST.action) {

                intent.dataString?.let {
                    val profileId = RandomUtils.getProfileIdFromDeeplink(it)
                    Handler(Looper.getMainLooper()).postDelayed(
                        {
                            navController?.navigate(
                                R.id.clubDetailsFragment,
                                bundleOf("clubId" to profileId)
                            )
                        },
                        500
                    )
                }
            } else if (action == InAppAction.OPEN_ZAP.action) {
                intent.dataString?.let {
                    Handler(Looper.getMainLooper()).postDelayed(
                        {
                            navController?.navigate(
                                R.id.homeAllZapBackListFragment,
                                bundleOf("zapId" to it)
                            )
                        }, 500
                    )
                }
            }
        }
    }

    private fun wireNavControllerListener(navController: NavController?) {
        navController?.addOnDestinationChangedListener { controller, destination, arguments ->
            when (destination.id) {
                R.id.homeAllZapListFragment, R.id.inAppNotifications -> {
                    if (navHostFragment?.childFragmentManager?.fragments?.isNotEmpty() == true) {
                        if (navHostFragment?.childFragmentManager?.fragments?.get(0)?.isVisible == true)
                            (requireActivity() as TurnipActivity).toggleBottomNavigationViewVisibility(
                                true
                            )
                    }
                }
                else -> {
                    (requireActivity() as TurnipActivity).toggleBottomNavigationViewVisibility(
                        false
                    )
                }
            }
        }
    }

    fun scrollUserTop(isFriendsFeed: Boolean) {
        if (isResumed && (isFriendsFeed && feedType == ZapFeedType.HOME || isFriendsFeed.not() && feedType == ZapFeedType.EXPLORE)) {
            if (navController?.currentDestination?.id == R.id.homeAllZapListFragment) {
                (navHostFragment?.childFragmentManager?.fragments?.get(0) as? HomeAllZapListFragment)?.scrollToTop()
            }
        }
    }

    companion object {
        const val FEED_TYPE = "feed_type"

        enum class ZapFeedType(val feedType: String) {
            EXPLORE(feedType = "explore_feed"),
            HOME(feedType = "friends_feed"),
            PROFILE(feedType = "profile_page"),
            ZAP_DETAILS(feedType = "zap_details_page"),
            NOTIFICATIONS(feedType = "notifications_page")
        }

        enum class StartDestination {
            DEFAULT,
            NOTIFICATION,
        }

        fun getInstance(feedType: ZapFeedType?, startDestination: StartDestination) =
            ZapContainerFragment(feedType, startDestination)

        const val TAG = "ZapContainerFragment"
    }
}