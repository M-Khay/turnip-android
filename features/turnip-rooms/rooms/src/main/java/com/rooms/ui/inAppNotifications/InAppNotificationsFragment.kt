package com.rooms.ui.inAppNotifications

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.core.app.NotificationManagerCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FragmentInappNotificationsBinding
import com.rooms.network.data.clubdetail.FollowProfileActionResponse
import com.rooms.network.data.clubdetail.FollowProfileResponse
import com.rooms.network.data.notificaton.FollowRequestsResponse
import com.rooms.network.data.notificaton.InAppNotificationItem
import com.rooms.network.data.notificaton.InAppNotificationsResponse
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.main.RoomSharedViewModel
import com.rooms.ui.navcontainer.ZapContainerFragment
import com.rooms.ui.room.bottomsheet.OnUnfollowConfirmationListener
import com.rooms.ui.room.bottomsheet.UnFollowConfirmationBottomSheet
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.util.Analytics
import com.turnipstyle.UiUtil.getTodayTimeStamp
import com.turnipstyle.UiUtil.getWeekTimeStamp
import com.turnipstyle.UiUtil.getYesterdayTimestamp
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.auth.util.UserUtil
import gg.turnip.platform.TurnipActivity
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.LiveEvent
import gg.turnip.streamer.utils.PermissionHelper


class InAppNotificationsFragment : BaseNavFragment() {

    private val viewModel: InAppNotificationsViewModel by viewModels()
    private val sharedViewModel: RoomSharedViewModel by viewModels()
    private var adapter: InAppNotificationsAdapter? = null

    val mBinding : FragmentInappNotificationsBinding by viewBinding(
        FragmentInappNotificationsBinding::bind)

    // Does not reply on BaseFragment to handle backpress on zaps home and explore page.
    val callback: OnBackPressedCallback =
        object : OnBackPressedCallback(true /* enabled by default */) {
            override fun handleOnBackPressed() {
                (requireActivity() as TurnipActivity).switchToPreviousTab()
            }
        }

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
        wireListener()
    }

    private fun wireListener() {
        mBinding.root.findViewById<View>(R.id.pnGoToSettings).setOnClickListener {
            val i = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:" + requireContext().packageName)
            )
            startActivity(i)
        }

        mBinding.root.findViewById<View>(R.id.turn_on_pn_notification).setOnClickListener {
            getPNPermission()
        }
    }

    private fun initView() {
        mBinding.notificationsRv.layoutManager = LinearLayoutManager(requireContext())
        mBinding.swipeRefresh.setOnRefreshListener { fetchNotifications() }

        adapter = InAppNotificationsAdapter(requireContext(), mutableListOf(),
            object : OnNotificationClickListener {
                override fun openProfile(id: String, anonymous: Boolean?) {
                    if (anonymous != true) {
                        findNavController().navigate(R.id.clubDetailsFragment, bundleOf("clubId" to id, "referrerPageType" to pageType,"referrerZapId" to ""))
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
                }

                override fun launchFollowRequestPage() {
                    findNavController().navigate(R.id.followRequestFragment)
                }

                override fun unFollowUser(
                    profileId: String,
                    profilePic: String,
                    needConfirmation: Boolean
                ) {
                    if (needConfirmation) {
                        UnFollowConfirmationBottomSheet.newInstance(profileId,profilePic,object :
                            OnUnfollowConfirmationListener {
                            override fun onUnFollowConfirmed(profileId: String, thumbnail: String) {
                                sharedViewModel.followClub(profileId,false,requireContext())
                                adapter?.onUnfollowConfirmed(profileId)

                            }
                        }).show(childFragmentManager,"UnFollowConfirmationBottomSheet")
                    } else {
                        sharedViewModel.followClub(profileId,false,requireContext())
                        adapter?.onUnfollowConfirmed(profileId)
                    }

                }
            })

        mBinding.notificationsRv.adapter = adapter
        mBinding.shimmerLayout.startShimmer();

    }

    override fun onStart() {
        super.onStart()
    }

    override fun onResume() {
        super.onResume()
        requireActivity().onBackPressedDispatcher.addCallback(this.viewLifecycleOwner, callback)
        logFeedViewEvent()
        checkPnPermissionState()
        fetchNotifications()
        NotificationManagerCompat.from(requireContext()).cancelAll();
    }

    fun checkPnPermissionState(){
        if (UserUtil.hasPnPermissionGranted(requireContext())) {
            hidePnPermissionHeader()
        } else if (UserUtil.hasPnPermissionPermanentlyDenied(this)||
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            showEnablePnPermissionFromSettingsHeader()
        } else {
            showRequestPnPermissionHeader()
        }
    }

    private fun wireObservers() {
        viewModel.allNotifications.observe(viewLifecycleOwner) {
            if (it is Success<InAppNotificationsResponse>) {
//                swipe_refresh.isRefreshing = false

                if (it.data.data.isEmpty()) {
                    mBinding.emptyNotifications.visibility = View.VISIBLE
                } else {
                    mBinding.emptyNotifications.visibility = View.GONE
                }

                if ((adapter?.itemCount ?: 0) < 2) {
                    populateNotifications(it.data.data)
                } else {
                    populateNotifications(it.data.data)
                    //adapter!!.onListUpdated(it.data.data)
                }
                mBinding.shimmerLayout.visibility = View.GONE
                mBinding.shimmerLayout.stopShimmer();
            } else {
                if((adapter?.itemCount ?: 0) == 0) {
                    mBinding.shimmerLayout.visibility = View.VISIBLE
                    mBinding.shimmerLayout.startShimmer();
                }
//                swipe_refresh.isRefreshing = it is Loading
            }
        }

        viewModel.allFollowRequest.observe(viewLifecycleOwner) {
            if (it is Success<FollowRequestsResponse>) {
                adapter?.onFollowRequestFetched(it.data)
            }
        }

        sharedViewModel.followClubResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<LiveEvent<FollowProfileResponse>> -> {
                    it.data.getContentIfNotHandled()?.data?.let {
                        adapter?.getFollowProfilesForID(it.followedProfileIds)?.forEach { profileInfo ->
                            ZapEventTrackerHelper(context).trackFollowAPI(
                                page_type = ZapContainerFragment.Companion.ZapFeedType.NOTIFICATIONS.feedType,
                                referrer_page_type = "",
                                referrer_zap_id = "",
                                viewing_profile_id = profileInfo.profileId,
                                viewing_profile_name = profileInfo.profileName,
                                viewing_profile_follow_state = "requested",
                                my_profile_follow_state = it.state,
                                isFollow = it.state == "following" || it.state == "requested",
                                analytics = it.analytics
                            )
                        }
                        fetchNotifications()
                    }
                }

                else -> {}
            }
        }

        sharedViewModel.followActionResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<LiveEvent<FollowProfileActionResponse>> -> {
                    it.data.getContentIfNotHandled()?.data?.let {
                        val profile = it.analytics?.asJsonObject?.entrySet()?.iterator()?.next();
                        profile?. let { keyValue ->
                            adapter?.getFollowProfilesForID(listOf(keyValue.key))?.forEach { profileInfo ->
                                ZapEventTrackerHelper(context).trackClickFollowAction(
                                    page_type = ZapContainerFragment.Companion.ZapFeedType.NOTIFICATIONS.feedType,
                                    referrer_page_type = "",
                                    referrer_zap_id = "",
                                    viewing_profile_id = profileInfo.profileId,
                                    viewing_profile_name = profileInfo.profileName,
                                    viewing_profile_follow_state = "requested",
                                    my_profile_follow_state = profileInfo.myFollowState,
                                    isConfirm = profileInfo.accepted,
                                    analytics = profile.value.asJsonObject
                                )
                            }
                        }
                        fetchNotifications()
                    }
                }

                else -> {}
            }
        }
    }

    private fun fetchNotifications() {
        viewModel.fetchAllNotifications()
        viewModel.fetchAllFollowRequest(AuthPrefsUtil.getPrimaryClubId())
    }

    private fun populateNotifications(data: List<InAppNotificationItem>) {
        val new: MutableList<InAppNotificationItem> = mutableListOf()
        val today: MutableList<InAppNotificationItem> = mutableListOf()
        val yesterday: MutableList<InAppNotificationItem> = mutableListOf()
        val week: MutableList<InAppNotificationItem> = mutableListOf()
        val month: MutableList<InAppNotificationItem> = mutableListOf()

        val todayTimestamp = getTodayTimeStamp()
        val yesterdayTimestamp = getYesterdayTimestamp()

        val weekTimestamp = getWeekTimeStamp()


        data.forEach {
            if (it.unread) {
                new.add(it)
            } else if (it.timestamp > todayTimestamp) {
                today.add(it)
            } else if (it.timestamp > yesterdayTimestamp) {
                yesterday.add(it)
            } else if (it.timestamp > weekTimestamp) {
                week.add(it)
            } else {
                month.add(it)
            }
        }

        val notificationsListToShow: MutableList<NotificationListItem> = mutableListOf()
        if (new.isNotEmpty()) {
            notificationsListToShow.add(
                NotificationListItem(
                    itemType = NotificationItemType.BANNER_ITEM,
                    data = getString(R.string.new_camel_case)
                )
            )
            new.forEach {
                notificationsListToShow.add(
                    NotificationListItem(
                        getAdapterItemTypeForItem(it.type),
                        it
                    )
                )
            }
        }

        if (today.isNotEmpty()) {
            notificationsListToShow.add(
                NotificationListItem(
                    itemType = NotificationItemType.BANNER_ITEM,
                    data = getString(R.string.today)
                )
            )
            today.forEach {
                notificationsListToShow.add(
                    NotificationListItem(
                        getAdapterItemTypeForItem(it.type),
                        it
                    )
                )
            }
        }

        if (yesterday.isNotEmpty()) {
            notificationsListToShow.add(
                NotificationListItem(
                    itemType = NotificationItemType.BANNER_ITEM,
                    data = getString(R.string.sb_text_yesterday)
                )
            )
            yesterday.forEach {
                notificationsListToShow.add(
                    NotificationListItem(
                        getAdapterItemTypeForItem(it.type),
                        it
                    )
                )
            }
        }

        if (week.isNotEmpty()) {
            notificationsListToShow.add(
                NotificationListItem(
                    itemType = NotificationItemType.BANNER_ITEM,
                    data = getString(R.string.this_week)
                )
            )
            week.forEach {
                notificationsListToShow.add(
                    NotificationListItem(
                        getAdapterItemTypeForItem(it.type),
                        it
                    )
                )
            }
        }

        if (month.isNotEmpty()) {
            notificationsListToShow.add(
                NotificationListItem(
                    itemType = NotificationItemType.BANNER_ITEM,
                    data = getString(R.string.this_month)
                )
            )
            month.forEach {
                notificationsListToShow.add(
                    NotificationListItem(
                        getAdapterItemTypeForItem(it.type),
                        it
                    )
                )
            }
        }
        populateItemList(notificationsListToShow)
    }

    private fun getAdapterItemTypeForItem(type: String): NotificationItemType {
        return when(type) {
            "follow" -> NotificationItemType.FOLLOW_ITEM
            "followRequest" -> NotificationItemType.FOLLOW_REQUEST
            "zap"-> NotificationItemType.ZAP_GUESS_RESULT
            else -> {
                NotificationItemType.ZAP_ITEM
            }
        }
    }

    private fun getRecentNotificationTimestamp(): Long {
        return System.currentTimeMillis() - 10 * 60 * 1000
    }

    private fun populateItemList(notificationsListToShow: MutableList<NotificationListItem>) {
        adapter?.onListFetched(notificationsListToShow)
    }


    private fun showRequestPnPermissionHeader() {
        mBinding.pnPermissionHeader.root.visibility = View.VISIBLE
        mBinding.root.findViewById<View>(R.id.turn_on_pn_notification).visibility = View.VISIBLE
        mBinding.root.findViewById<View>(R.id.pnGoToSettings).visibility = View.GONE
    }

    private fun showEnablePnPermissionFromSettingsHeader() {
        mBinding.pnPermissionHeader.root.visibility = View.VISIBLE
        mBinding.root.findViewById<View>(R.id.turn_on_pn_notification).visibility = View.GONE
        mBinding.root.findViewById<View>(R.id.pnGoToSettings).visibility = View.VISIBLE
    }

    private fun hidePnPermissionHeader() {
        mBinding.pnPermissionHeader.root.visibility = View.GONE
    }

    private fun getPNPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (PermissionHelper.shouldAskPermission() && !PermissionHelper.hasPermissionsGranted(
                    requireContext(), listOf(Manifest.permission.POST_NOTIFICATIONS)
                )
            ) {
                PermissionHelper.requestPermissions(
                    this,
                    listOf(Manifest.permission.POST_NOTIFICATIONS),
                    PermissionHelper.REQUEST_CODE_PERMISSION_POST_NOTIFICATION
                )
            }

        }
    }

    override fun onPause() {
        super.onPause()
        pageViewTimeStamp?.let {
            ZapEventTrackerHelper(requireContext()).trackPageViewDuration(
                eventName = Analytics.TRACK_VIEW_NOTIFICATIONS,
                startTime = pageViewTimeStamp,
                null,null
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        when (requestCode) {
            PermissionHelper.REQUEST_CODE_PERMISSION_POST_NOTIFICATION -> {

                if (PermissionHelper.hasPermissionsGranted(
                        requireContext(),
                        listOf(Manifest.permission.POST_NOTIFICATIONS)
                    )
                ) {
                    hidePnPermissionHeader()
                } else {
                    if (UserUtil.hasPnPermissionPermanentlyDenied(this)) {
                        showEnablePnPermissionFromSettingsHeader()
                    } else {
                        showRequestPnPermissionHeader()
                    }
                }
            }
            else -> {
                super.onRequestPermissionsResult(requestCode, permissions, grantResults)
            }
        }
    }

    val pageType = ZapContainerFragment.Companion.ZapFeedType.NOTIFICATIONS.feedType

    private fun logFeedViewEvent() {
        pageViewTimeStamp = System.currentTimeMillis()
        ZapEventTrackerHelper(requireContext()).trackPageViewEvent(pageType =  pageType)
    }

    val TAG = "InAppNotifications"

}