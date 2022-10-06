package com.rooms.ui.inAppNotifications

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.rooms.network.data.notificaton.InAppNotificationItem
import com.rooms.network.data.notificaton.InAppNotificationsResponse
import com.rooms.network.data.notificaton.NotificationType
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.main.RoomSharedViewModel
import com.turnipstyle.UiUtil.getTodayTimeStamp
import com.turnipstyle.UiUtil.getWeekTimeStamp
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.fragment_inapp_notifications.*

class InAppNotificationsFragment : BaseNavFragment() {

    private val viewModel: InAppNotificationsViewModel by viewModels()
    private val sharedViewModel: RoomSharedViewModel by viewModels()


    private var adapter: InAppNotificationsAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_inapp_notifications, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        back_icon.setOnClickListener {
            findNavController().popBackStack()
        }

        notifications_rv.layoutManager = LinearLayoutManager(requireContext())

        wireObservers()
        viewModel.fetchAllNotifications()
    }

    private fun wireObservers() {
        viewModel.allNotifications.observe(viewLifecycleOwner) {
            if (it is Success<InAppNotificationsResponse>) {
                populateNotifications(it.data.data)
            }
        }

        sharedViewModel.followClubResponse.observe(viewLifecycleOwner) {
            when(it) {
                is Success<Any> -> {
                    viewModel.fetchAllNotifications()
                }
            }
        }
    }

    private fun populateNotifications(data: List<InAppNotificationItem>) {
        val unread: MutableList<InAppNotificationItem> = mutableListOf()
        val recent: MutableList<InAppNotificationItem> = mutableListOf()
        val week: MutableList<InAppNotificationItem> = mutableListOf()
        val month: MutableList<InAppNotificationItem> = mutableListOf()

        val todayTimestamp = getTodayTimeStamp()
        val weekTimestamp = getWeekTimeStamp()


        data.forEach {
            if (it.unread) {
                unread.add(it)
            } else if (it.timestamp > todayTimestamp) {
                recent.add(it)
            } else if (it.timestamp > weekTimestamp) {
                week.add(it)
            } else {
                month.add(it)
            }
        }

        val notificationsListToShow: MutableList<NotificationListItem> = mutableListOf()
        if (unread.isNotEmpty()) {
            notificationsListToShow.add(
                NotificationListItem(
                    itemType = NotificationItemType.BANNER_ITEM,
                    data = getString(R.string.new_camel_case)
                )
            )
            unread.forEach {
                notificationsListToShow.add( NotificationListItem(
                    if (it.zapId == null) NotificationItemType.FOLLOW_ITEM else NotificationItemType.ZAP_ITEM, it)
                )
            }
        }

        if (recent.isNotEmpty()) {
            notificationsListToShow.add(
                NotificationListItem(
                    itemType = NotificationItemType.BANNER_ITEM,
                    data = getString(R.string.today)
                )
            )
            recent.forEach {
                notificationsListToShow.add( NotificationListItem(
                    if (it.zapId == null) NotificationItemType.FOLLOW_ITEM else NotificationItemType.ZAP_ITEM, it)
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
                notificationsListToShow.add( NotificationListItem(
                    if (it.zapId == null) NotificationItemType.FOLLOW_ITEM else NotificationItemType.ZAP_ITEM, it)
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
                notificationsListToShow.add( NotificationListItem(
                    if (it.zapId == null) NotificationItemType.FOLLOW_ITEM else NotificationItemType.ZAP_ITEM, it)
                )
            }
        }
        populateItemList(notificationsListToShow)
    }

    private fun populateItemList(notificationsListToShow: MutableList<NotificationListItem>) {

            adapter = InAppNotificationsAdapter(requireContext(),notificationsListToShow
            ) { view,position,data ->
                if (data.type ==  NotificationType.ZAPBACK.type || data.type == NotificationType.ZAP_REACTION.type) {
                    findNavController().navigate(InAppNotificationsFragmentDirections.actionInAppNotificationsFragmentToAllZapBackListFragment(data.zapId!!))
                } else if (data.type == NotificationType.FOLLOW.type) {
                    sharedViewModel.followClub(data.profileList[0].profileId,data.profileList[0].followed.not(),requireContext())
                }
            }
            notifications_rv.adapter = adapter

    }

     val TAG = "InAppNotifications"

}