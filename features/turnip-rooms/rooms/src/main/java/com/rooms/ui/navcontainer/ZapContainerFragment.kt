package com.rooms.ui.navcontainer

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import com.example.rooms_ui.R
import gg.turnip.platform.TurnipActivity

class ZapContainerFragment(val feedType: ZapFeedType) : Fragment() {

    private var navController: NavController? = null
    var navHostFragment : NavHostFragment? = null

    constructor() : this(ZapFeedType.HOME)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_zap_container, container, false)

        navHostFragment =
            childFragmentManager.findFragmentById(R.id.zap_nav_host_container) as NavHostFragment?
        navController = navHostFragment?.navController
        wireNavControllerListener(navController)
        return view
    }

    private fun wireNavControllerListener(navController: NavController?) {

            navController?.addOnDestinationChangedListener { controller, destination, arguments ->
                when (destination.id) {
                    R.id.homeAllZapListFragment -> {
                        if (navHostFragment?.childFragmentManager?.fragments?.get(0)?.isVisible == true)
                            (requireActivity() as TurnipActivity).toggleBottomNavigationViewVisibility(
                                true
                            )
                    }
                    else -> {
                        (requireActivity() as TurnipActivity).toggleBottomNavigationViewVisibility(
                            false
                        )
                    }
                }
            }
    }

    companion object {
        const val FEED_TYPE = "feed_type"
       enum class ZapFeedType{
           OPEN_EXPLORE,
           EXPLORE,
           HOME,
           PROFILE
       }
        fun getInstance(feedType: ZapFeedType) = ZapContainerFragment(feedType)
    }
}