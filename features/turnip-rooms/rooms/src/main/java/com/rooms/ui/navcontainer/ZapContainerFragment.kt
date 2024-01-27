package com.rooms.ui.navcontainer

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import com.example.rooms_ui.R
import com.rooms.ui.zap.BaseZapFragment
import com.rooms.ui.zap.home.HomeAllZapListFragment
import com.turnipstyle.util.RandomUtils
import gg.turnip.platform.TurnipActivity
import gg.turnip.streamer.data.InAppAction
import gg.turnip.streamer.utils.Constants

class ZapContainerFragment(val feedType: ZapFeedType?, val startDestination: StartDestination) :
    Fragment() {

    private var navController: NavController? = null
    var navHostFragment: NavHostFragment? = null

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
                return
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
                return
            }
        }
    }

    private fun launchDeepLink(action: String?) {
        val topFragment: Fragment? = (navHostFragment?.childFragmentManager?.fragments?.get(0))
        if (action.isNullOrEmpty().not() && topFragment is BaseZapFragment) {
            topFragment.openAnyDeepLink(action!!)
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

    fun openAppDeepLink(deeplink: String) {
        launchDeepLink(deeplink)
    }

    companion object {
        const val FEED_TYPE = "feed_type"

        enum class ZapFeedType(val feedType: String) {
            EXPLORE(feedType = "explore_feed"),
            HOME(feedType = "friends_feed"),
            PROFILE(feedType = "profile_page"),
            ZAP_DETAILS(feedType = "zap_details_page"),
            NOTIFICATIONS(feedType = "notifications_page"),
            FEED_PAGE(feedType = "tag_feed_page");

            companion object {
                fun getZapFeedTypeForString(feedType: String): ZapFeedType {
                    when (feedType) {
                        EXPLORE.feedType -> {
                            return EXPLORE
                        }
                        HOME.feedType -> {
                            return HOME
                        }
                        PROFILE.feedType -> {
                            return PROFILE
                        }
                        ZAP_DETAILS.feedType -> {
                            return ZAP_DETAILS
                        }
                        NOTIFICATIONS.feedType -> {
                            return NOTIFICATIONS
                        }
                        FEED_PAGE.feedType -> {
                            return FEED_PAGE
                        }
                        else -> {
                            return HOME
                        }
                    }
                }
            }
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