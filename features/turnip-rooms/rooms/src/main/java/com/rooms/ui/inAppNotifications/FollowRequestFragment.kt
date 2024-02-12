package com.rooms.ui.inAppNotifications

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FragmentFollowRequestBinding
import com.rooms.network.data.clubdetail.FollowProfileActionResponse
import com.rooms.network.data.clubdetail.FollowProfileResponse
import com.rooms.network.data.notificaton.FollowRequestsResponse
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.main.RoomSharedViewModel
import com.rooms.ui.navcontainer.ZapContainerFragment
import com.rooms.ui.room.bottomsheet.OnUnfollowConfirmationListener
import com.rooms.ui.room.bottomsheet.UnFollowConfirmationBottomSheet
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.util.Analytics
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.LiveEvent

class FollowRequestFragment : BaseNavFragment() {

    private val sharedViewModel: RoomSharedViewModel by viewModels()
    private val viewModel: InAppNotificationsViewModel by viewModels()

    private var adapter: FollowRequestAdapter? = null

    val mBinding : FragmentFollowRequestBinding by viewBinding(
        FragmentFollowRequestBinding::bind)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        wireObservers()
        fetchFollowRequest()
    }


    private fun initView() {

        mBinding.backIcon.setOnClickListener {
            findNavController().popBackStack()
        }

        mBinding.followRequestRV.layoutManager = LinearLayoutManager(requireContext())

        adapter = FollowRequestAdapter(requireContext(), mutableListOf(),
            object : OnNotificationClickListener {
                override fun openProfile(id: String, anonymous: Boolean?) {
                    if (anonymous != true) {
                        findNavController().navigate(R.id.clubDetailsFragment, bundleOf("clubId" to id,
                            "referrerPageType" to pageType,"referrerZapId" to ""))
                    }
                }

                override fun openZap(zapId: String) {

                    findNavController().navigate(
                        R.id.homeAllZapBackListFragment,
                        bundleOf("zapId" to zapId)
                    )
                }

                override fun followUser(id: String) {
                    sharedViewModel.followClub(id, true, requireContext())
                }

                override fun confirmFollowRequest(
                    profileId: String,
                    profileName: String,
                    myFollowState: String,
                    profileFollowState: String
                ) {
                    sharedViewModel.followAction(profileId, true)
                }

                override fun deleteFollowRequest(profileId: String, profileName : String, myFollowState : String, profileFollowState: String) {
                    sharedViewModel.followAction(profileId, false)
                    adapter?.deleteRequest(profileId)
                }

                override fun launchFollowRequestPage() {
                    //do nothing
                }

                override fun unFollowUser(
                    profileId: String,
                    profilePic: String,
                    needConfirmation: Boolean
                ) {
                    if (needConfirmation) {
                                UnFollowConfirmationBottomSheet.newInstance(profileId,profilePic,object : OnUnfollowConfirmationListener {
                                    override fun onUnFollowConfirmed(
                                        profileId: String,
                                        thumbnail: String
                                    ) {
                                        sharedViewModel.followClub(profileId,false,requireContext())
                                        adapter?.unFollowConfirmed(profileId)
                                    }
                                }).show(childFragmentManager,"UnFollowConfirmationBottomSheet")
                            } else {
                        sharedViewModel.followClub(profileId,false,requireContext())
                        adapter?.unFollowConfirmed(profileId)
                            }
                        }

                    })
        mBinding.followRequestRV.adapter = adapter
    }

    private fun wireObservers() {

        viewModel.allFollowRequest.observe(viewLifecycleOwner) {
            if (it is Success<FollowRequestsResponse>) {
                val requests = it.data.data
                if (requests.requests.isEmpty()){
                    mBinding.noRequestView.visibility = View.VISIBLE
                } else {
                    mBinding.noRequestView.visibility = View.GONE
                }
                adapter?.addAllFollowRequests(requests)
            }
        }

        sharedViewModel.followActionResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<LiveEvent<FollowProfileActionResponse>> -> {

                    it.data.getContentIfNotHandled()?.data?.let {

                        it.analytics?.asJsonObject?.entrySet()?.iterator()?.next()?. let { keyValue ->
                            adapter?.getProfilesForIds(listOf(keyValue.key))?.forEach { profileInfo ->
                                ZapEventTrackerHelper(context).trackClickFollowAction(
                                    page_type = ZapContainerFragment.Companion.ZapFeedType.NOTIFICATIONS.feedType,
                                    referrer_page_type = "",
                                    referrer_zap_id = "",
                                    viewing_profile_id = profileInfo.followerProfileId,
                                    viewing_profile_name = profileInfo.followerName,
                                    viewing_profile_follow_state = "requested",
                                    my_profile_follow_state = profileInfo.myFollowState,
                                    isConfirm = profileInfo.profileFollowState == "following",
                                    analytics = it.analytics
                                )
                            }
                        }
                    }
                }

                else -> {}
            }
        }

        sharedViewModel.followClubResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<LiveEvent<FollowProfileResponse>> -> {
                    it.data.getContentIfNotHandled()?.data?.let {response ->
                        adapter?.getProfilesForIds(response.followedProfileIds)?.forEach {item ->
                            ZapEventTrackerHelper(context).trackFollowAPI(
                                page_type = pageType,
                                referrer_page_type =  "", referrer_zap_id = "", viewing_profile_id = item.followerProfileId,
                                viewing_profile_name = item.followerName, viewing_profile_follow_state = item.profileFollowState, my_profile_follow_state = response.state,
                                isFollow = response.state == "following" || response.state == "requested",
                                analytics = response.analytics
                            )
                        }

                    }
                }
                    //fetchFollowRequest()
                else -> {}
            }
        }
    }

    override fun onPause() {
        super.onPause()
        pageViewTimeStamp?.let {
            ZapEventTrackerHelper(requireContext()).trackPageViewDuration(
                eventName = Analytics.TRACK_VIEW_ALL_FOLLOW_REQ,
                startTime = pageViewTimeStamp,
                null,null
            )
        }
    }

    override fun onResume() {
        super.onResume()
        logFeedViewEvent()
    }

    val pageType = "all_follow_requests_page"

    private fun logFeedViewEvent() {
        pageViewTimeStamp = System.currentTimeMillis()
        ZapEventTrackerHelper(requireContext()).trackPageViewEvent(pageType =  pageType)
    }

    private fun fetchFollowRequest() {
        viewModel.fetchAllFollowRequest(AuthPrefsUtil.getPrimaryClubId())
    }



}