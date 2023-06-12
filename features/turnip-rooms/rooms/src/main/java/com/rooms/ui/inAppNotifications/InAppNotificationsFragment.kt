package com.rooms.ui.inAppNotifications

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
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
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.platform.TurnipActivity
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.fragment_inapp_notifications.*

class InAppNotificationsFragment : BaseNavFragment() {

    private val viewModel: InAppNotificationsViewModel by viewModels()
    private val sharedViewModel: RoomSharedViewModel by viewModels()
    private var adapter: InAppNotificationsAdapter? = null

    // Does not reply on BaseFragment to handle backpress on zaps home and explore page.
    val callback: OnBackPressedCallback =
        object : OnBackPressedCallback(true /* enabled by default */) {
            override fun handleOnBackPressed() {
                (requireActivity() as TurnipActivity).switchBottomNaviationTab(
                    0
                )
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_inapp_notifications, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        wireObservers()
    }

    private fun initView() {

        notifications_rv.layoutManager = LinearLayoutManager(requireContext())

        swipe_refresh.setOnRefreshListener { fetchNotifications() }

        adapter = InAppNotificationsAdapter(requireContext(), mutableListOf(),
            object : OnNotificationClickListener {
                override fun openProfile(id: String, anonymous: Boolean?) {
                    if (anonymous != true) {
                        findNavController().navigate(R.id.clubDetailsFragment, bundleOf("clubId" to id))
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

                override fun confirmFollowRequest(profileId: String) {
                    sharedViewModel.followAction(profileId, true)
                }

                override fun deleteFollowRequest(profileId: String) {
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
                        adapter?.onUnfollowConfirmed(profileId)
                    }

                }
            })


        notifications_rv.adapter = adapter
    }

    override fun onStart() {
        super.onStart()
        fetchNotifications()
    }

    override fun onResume() {
        super.onResume()
        requireActivity().onBackPressedDispatcher.addCallback(this.viewLifecycleOwner, callback)
        logFeedViewEvent()
    }

    private fun wireObservers() {
        viewModel.allNotifications.observe(viewLifecycleOwner) {
            if (it is Success<InAppNotificationsResponse>) {
                swipe_refresh.isRefreshing = false

                if (it.data.data.isEmpty()) {
                    empty_notifications.visibility = View.VISIBLE
                } else {
                    empty_notifications.visibility = View.GONE
                }

                if ((adapter?.itemCount ?: 0) < 2) {
                    populateNotifications(it.data.data)
                } else {
                    populateNotifications(it.data.data)
                    //adapter!!.onListUpdated(it.data.data)
                }
            } else swipe_refresh.isRefreshing = it is Loading
        }

        viewModel.allFollowRequest.observe(viewLifecycleOwner) {
            if (it is Success<FollowRequestsResponse>) {
                adapter?.onFollowRequestFetched(it.data)
            }
        }

        sharedViewModel.followClubResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<Any> -> {
                    fetchNotifications()
                }
            }
        }

        sharedViewModel.followActionResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<Any> -> {
                    fetchNotifications()
                }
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

    private fun logFeedViewEvent() {
        pageViewTimeStamp = System.currentTimeMillis()
        ZapEventTrackerHelper(requireContext()).trackPageViewEvent(pageType =  ZapContainerFragment.Companion.ZapFeedType.NOTIFICATIONS.feedType)
    }

    val TAG = "InAppNotifications"

}