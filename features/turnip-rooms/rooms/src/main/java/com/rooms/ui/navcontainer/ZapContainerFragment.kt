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
import com.bumptech.glide.Glide
import com.bumptech.glide.MemoryCategory
import com.example.rooms_ui.R
import gg.turnip.platform.TurnipActivity
import gg.turnip.streamer.data.InAppAction
import gg.turnip.streamer.utils.Constants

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onNewIntent(requireActivity().intent)
    }

    fun onNewIntent(intent: Intent?) {
        if (intent?.getStringExtra(Constants.ACTION) == InAppAction.OPEN_PROFILE.action) {
            intent.dataString?.let {
                Handler(Looper.getMainLooper()).postDelayed(
                    {navController?.navigate(R.id.clubDetailsFragment, bundleOf("clubId" to it))},1000
                )
            }
        } else if (intent?.getStringExtra(Constants.ACTION) == InAppAction.OPEN_ZAP.action) {
            intent.dataString?.let {
                Handler(Looper.getMainLooper()).postDelayed(
                    {navController?.navigate(R.id.allZapBackListFragment, bundleOf("zapId" to it))},1000
                )
            }
        }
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

//    override fun onStart() {
//        super.onStart()
//        Glide.get(requireContext()).setMemoryCategory(MemoryCategory.HIGH);
//    }
//
//    override fun onStop() {
//        super.onStop()
//        Glide.get(requireContext()).setMemoryCategory(MemoryCategory.NORMAL);
//    }

    companion object {
        const val FEED_TYPE = "feed_type"
       enum class ZapFeedType{
           EXPLORE,
           HOME,
           PROFILE
       }
        fun getInstance(feedType: ZapFeedType) = ZapContainerFragment(feedType)
    }
}