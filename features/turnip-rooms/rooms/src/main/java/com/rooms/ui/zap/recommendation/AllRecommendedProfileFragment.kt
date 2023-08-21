package com.rooms.ui.zap.recommendation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.rooms.network.data.clubdetail.FollowState
import com.rooms.network.data.zap.Profile
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.zap.adapter.OnItemClickListener
import com.rooms.ui.zap.adapter.RecommendedProfileListInFeedAdapter
import com.rooms.ui.zap.home.HomeAllZapListViewModel
import com.rooms.ui.zap.home.HomeZapSharedViewModel
import kotlinx.android.synthetic.main.fragment_all_recommended_profile.*

class AllRecommendedProfileFragment : BaseNavFragment() {

    val homeZapSharedViewModel: HomeZapSharedViewModel by activityViewModels()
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
        val layoutManager = LinearLayoutManager(
            context, LinearLayoutManager.VERTICAL, false
        )

        adapter = RecommendedProfileListInFeedAdapter(false,0,RecommendedProfileListInFeedAdapter.UIStyle.LIST)
        adapter?.setRecommedationCTAClickListener(onRecommendationCTAClickListener)
        adapter?.setRemoveRecommendationClickListener(removeRecommendationClickListener)
        adapter?.setOnUserProfileClickListener(onRecommendedUserProfileClickListener)
        rvAllRecommendation.layoutManager = layoutManager;
        rvAllRecommendation.adapter = adapter;
        wireObserver()
        wireListener()
    }

    private fun wireListener() {
        back.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun wireObserver() {
        homeZapSharedViewModel.storedRecommendedProfileListForFollow.observe(viewLifecycleOwner) { recommendedProfileList ->
            adapter?.setRecommendedProfileList(
                recommendedProfileList.profileList.toMutableList()
            )
        }
    }

    private val onRecommendationCTAClickListener = object : OnItemClickListener<Profile> {
        override fun onItemClick(view: View?, position: Int, data: Profile) {
//            adapter?.updateRecommendedProfileOnProfileList(data)
            homeZapSharedViewModel.followRecommendedProfile(data,data.profileId, requireContext())
        }
    }

    private val removeRecommendationClickListener = object : OnItemClickListener<Profile> {
        override fun onItemClick(view: View?, position: Int, data: Profile) {
            homeZapSharedViewModel.removeRecommendedProfile(data,data.profileId, requireContext())
//            adapter?.removeRecommendedProfileFromList(data)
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

        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            AllRecommendedProfileFragment().apply {
            }
    }
}