package com.rooms.ui.zap.recommendation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.example.rooms_ui.R
import com.rooms.network.data.clubdetail.FollowState
import com.rooms.network.data.zap.Profile
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.zap.adapter.OnItemClickListener
import com.rooms.ui.zap.adapter.RecommendedProfileListInFeedAdapter
import com.rooms.ui.zap.home.HomeAllZapListViewModel
import kotlinx.android.synthetic.main.fragment_all_recommended_profile.*

class AllRecommendedProfileFragment : BaseNavFragment() {

    val allZapListViewMode: HomeAllZapListViewModel by viewModels()
    var adapter: RecommendedProfileListInFeedAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_all_recommended_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val layoutManager = GridLayoutManager(requireContext(), 2)
        adapter = RecommendedProfileListInFeedAdapter()
        adapter?.setRecommedationCTAClickListener(onRecommendationCTAClickListener)
        adapter?.setRemoveRecommendationClickListener(removeRecommendationClickListener)
        adapter?.setOnUserProfileClickListener(onRecommendedUserProfileClickListener)
        rvAllRecommendation.layoutManager = layoutManager;
        rvAllRecommendation.adapter = adapter;
        allZapListViewMode.getRecommendedProfilesForHomeFeed()
        wireObserver()
        wireListener()
    }

    private fun wireListener() {
        back.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun wireObserver() {
        allZapListViewMode.recommendedProfileListForFollow.observe(viewLifecycleOwner) { recommendedProfileList ->
            adapter?.setRecommendedProfileList(
                recommendedProfileList.profileList.toMutableList()
            )
        }
    }

    private val onRecommendationCTAClickListener = object : OnItemClickListener<Profile> {
        override fun onItemClick(view: View?, position: Int, data: Profile) {
            var follow = false
            if (data.private) {
                if (data.myFollowState == FollowState.FOLLOWING.state || data.myFollowState == FollowState.REQUESTED.state) {
                    data.myFollowState = FollowState.NOT_FOLLOWING.state
                } else {
                    follow = true
                    data.myFollowState = FollowState.REQUESTED.state
                }
            } else if (data.myFollowState == FollowState.FOLLOWING.state) {
                data.myFollowState = FollowState.NOT_FOLLOWING.state
            } else if (data.myFollowState == FollowState.NOT_FOLLOWING.state) {
                data.myFollowState = FollowState.FOLLOWING.state
                follow = true
            }
            adapter?.updateRecommendedProfileOnProfileList(data)
            allZapListViewMode.followRecommendedProfile(data.profileId, follow, requireContext())
        }
    }

    private val removeRecommendationClickListener = object : OnItemClickListener<Profile> {
        override fun onItemClick(view: View?, position: Int, data: Profile) {
            allZapListViewMode.removeRecommendedProfile(data.profileId, requireContext())
            adapter?.removeRecommendedProfileFromList(data)
        }
    }

    private val onRecommendedUserProfileClickListener = object : OnItemClickListener<Profile> {
        override fun onItemClick(view: View?, position: Int, data: Profile) {
            openProfile(data.profileId)

        }
    }

    private fun openProfile(data: String) {
        findNavController().navigate(R.id.clubDetailsFragment, bundleOf("clubId" to data))
    }

    companion object {

        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            AllRecommendedProfileFragment().apply {
            }
    }
}