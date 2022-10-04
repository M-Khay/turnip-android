package com.rooms.ui.inAppNotifications

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.rooms_ui.R
import com.rooms.network.data.notificaton.InAppNotificationItem
import com.rooms.network.data.notificaton.InAppNotificationsResponse
import com.rooms.ui.BaseNavFragment
import com.turnipstyle.UiUtil.getTodayTimeStamp
import com.turnipstyle.UiUtil.getWeekTimeStamp
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.fragment_inapp_notifications.*
import java.time.ZonedDateTime

class InAppNotificationsFragment : BaseNavFragment() {

    private val viewModel : InAppNotificationsViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_inapp_notifications,container,false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        back_icon.setOnClickListener {
            findNavController().popBackStack()
        }

        wireObservers()
        viewModel.fetchAllNotifications()
    }

    private fun wireObservers() {
        viewModel.allNotifications.observe(viewLifecycleOwner) {
            if (it is Success<InAppNotificationsResponse>) {
                populateNotifications(it.data.data)
            }
        }
    }

    private fun populateNotifications(data: List<InAppNotificationItem>) {
        val unread : MutableList<InAppNotificationItem> = mutableListOf()
        val todayTime : MutableList<InAppNotificationItem> = mutableListOf()
        val week : MutableList<InAppNotificationItem> = mutableListOf()
        val month : MutableList<InAppNotificationItem> = mutableListOf()

        val todayTimestamp = getTodayTimeStamp()
        val weekTimestamp = getWeekTimeStamp()


        data.forEach {
            if (it.unread) {
                unread.add(it)
            } else if (it.timestamp > todayTimestamp) {
                todayTime.add(it)
            } else if (it.timestamp > weekTimestamp) {
                week.add(it)
            } else {
                month.add(it)
            }
        }
    }


}