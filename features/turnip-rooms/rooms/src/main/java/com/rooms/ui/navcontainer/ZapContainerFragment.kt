package com.rooms.ui.navcontainer

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.NavHostFragment
import com.example.rooms_ui.R

class ZapContainerFragment : Fragment() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_zap_container, container, false)
        arguments?.getString(CLUBID)?.let { clubId ->
            val bundle = Bundle().apply {
                putString(CLUBID, clubId)
            }
            val navHostFragment =
                childFragmentManager.findFragmentById(R.id.zap_nav_host_container) as NavHostFragment?

            val navController = navHostFragment?.navController
            navController?.setGraph(R.navigation.zap_container_nav_graph)
            navController?.navigate(R.id.homeAllZapListFragment,bundle)
        }
        return view
    }

    companion object {
        const val CLUBID = "clubId"
        fun getInstance(clubId: String) = ZapContainerFragment().apply {
            arguments = Bundle().apply {
                putString(CLUBID, clubId)

            }
        }
    }
}