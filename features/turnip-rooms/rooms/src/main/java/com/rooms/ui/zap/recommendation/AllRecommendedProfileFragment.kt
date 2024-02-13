package com.rooms.ui.zap.recommendation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.rooms.network.data.clubdetail.FollowProfileResponse
import com.rooms.network.data.clubdetail.FollowState
import com.rooms.network.data.zap.Profile
import com.rooms.ui.zap.BaseZapFragment
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.ui.zap.adapter.OnFeedItemClickListener
import com.rooms.ui.zap.adapter.OnItemClickListener
import com.rooms.ui.zap.adapter.RecommendedProfileListInFeedAdapter
import com.rooms.util.Analytics
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.LiveEvent

class AllRecommendedProfileFragment : BaseZapFragment(R.layout.fragment_all_recommended_profile) {

    var adapter: RecommendedProfileListInFeedAdapter? = null
    val args : AllRecommendedProfileFragmentArgs by navArgs()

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

        adapter = RecommendedProfileListInFeedAdapter(false,0,RecommendedProfileListInFeedAdapter.UIStyle.LIST, (args.widgetFeedRank ).toInt() )
        adapter?.setRecommedationCTAClickListener(onRecommendationCTAClickListener)
        adapter?.setRemoveRecommendationClickListener(removeRecommendationClickListener)
        adapter?.setOnUserProfileClickListener(onRecommendedUserProfileClickListener)
        val rvAllRecommendation = view.findViewById<RecyclerView>(R.id.rvAllRecommendation)
        rvAllRecommendation.layoutManager = layoutManager;
        rvAllRecommendation.adapter = adapter;
        wireObserver()
        wireListener()
    }

    private fun wireListener() {
        requireView().findViewById<View>(R.id.back).setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun wireObserver() {
        homeZapSharedViewModel.storedRecommendedProfileListForFollow.observe(viewLifecycleOwner) { recommendedProfileList ->
            adapter?.setRecommendedProfileList(
                recommendedProfileList.profileList.toMutableList(),
                0
            )
        }



        homeZapSharedViewModel.followRecommendedProfileResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<LiveEvent<FollowProfileResponse>> -> {
                    it.data.getContentIfNotHandled()?.data?.let { response ->
                        adapter?.findProfilesForId(response.followedProfileIds)?.forEach { profile ->
                                ZapEventTrackerHelper(context).trackFollowAPI(
                                    page_type = "follow_recommendations_page",
                                    referrer_page_type = "",
                                    referrer_zap_id = "",
                                    viewing_profile_id = profile.profileId,
                                    viewing_profile_name = profile.name,
                                    viewing_profile_follow_state = profile.profileFollowState,
                                    my_profile_follow_state = profile.myFollowState,
                                    isFollow = response.state == "following" || response.state == "requested",
                                    analytics = response.analytics
                                )
                            }
                    }
                }

                else -> {}
            }
        }
    }

    private val onRecommendationCTAClickListener = object : OnFeedItemClickListener<Profile> {
        override fun onItemClick(view: View?, position: Int, feedPosition: Int, data: Profile) {
//            adapter?.updateRecommendedProfileOnProfileList(data)
            ZapEventTrackerHelper(context).trackClickFollow(
                page_type = "follow_recommendations_page",
                referrer_page_type =  "", referrer_zap_id = "", viewing_profile_id = data.profileId,
                viewing_profile_name = data.name, viewing_profile_follow_state = data.profileFollowState,
                my_profile_follow_state = data.myFollowState,
                isFollow = data.myFollowState == FollowState.NOT_FOLLOWING.state
            )
            homeZapSharedViewModel.followRecommendedProfile(data,data.profileId, requireContext())
        }
    }

    private val removeRecommendationClickListener = object : OnItemClickListener<Profile> {
        override fun onItemClick(view: View?, position: Int, data: Profile) {
            homeZapSharedViewModel.removeRecommendedProfile(data,data.profileId, requireContext())
            adapter?.removeRecommendedProfileFromList(data)
        }
    }

    private val onRecommendedUserProfileClickListener = object : OnItemClickListener<Profile> {
        override fun onItemClick(view: View?, position: Int, data: Profile) {
            openProfile(data.profileId)

        }
    }

    private fun openProfile(data: String) {
        findNavController().navigate(R.id.clubDetailsFragment, bundleOf("clubId" to data,"referrerPageType" to pageType,"referrerZapId" to ""))
    }

    override fun onResume() {
        super.onResume()
        logFeedViewEvent()
    }

    private fun logFeedViewEvent() {
        pageViewTimeStamp = System.currentTimeMillis()
        ZapEventTrackerHelper(requireContext()).trackPageViewEvent(pageType = pageType)
    }

    val pageType = Analytics.TRACK_FOLLOW_RECOMMENDATION_PAGE


    override fun onPause() {
        super.onPause()

        pageViewTimeStamp?.let {
            ZapEventTrackerHelper(requireContext()).trackPageViewDurationWithCount(
                eventName = Analytics.TRACK_VIEW_FOLLOW_RECOMMENDATION_PAGE,
                startTime = pageViewTimeStamp,
                listOf( Pair("widget_feed_rank",args.widgetFeedRank))
            )
        }
    }

}