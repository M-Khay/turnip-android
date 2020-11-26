package com.rooms.ui.navcontainer

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toolbar
import androidx.fragment.app.Fragment
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import com.example.rooms_ui.R
import gg.turnip.platform.TurnipActivity

class RoomContainerFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_room_container, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // val toolbar = view.findViewById<Toolbar>(R.id.room_toolbar)

        val navHostFragment = childFragmentManager.findFragmentById(R.id.room_nav_host_container) as NavHostFragment? ?: return

        val navController = navHostFragment.navController


        //val appBarConfig = AppBarConfiguration(navController.graph)



        //toolbar.setupWithNavController(navController, appBarConfig)
        wireNavControllerListener(navController)
    }

    private fun wireNavControllerListener(navController: NavController) {
        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.roomsListFragment -> (requireActivity() as TurnipActivity).toggleBottomNavigationViewVisibility(
                    true
                )
                else -> (requireActivity() as TurnipActivity).toggleBottomNavigationViewVisibility(
                    false
                )
            }
        }
    }
}