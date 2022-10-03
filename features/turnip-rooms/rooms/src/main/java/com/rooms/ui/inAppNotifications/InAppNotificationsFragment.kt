package com.rooms.ui.inAppNotifications

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.rooms_ui.R
import com.rooms.ui.BaseNavFragment
import kotlinx.android.synthetic.main.fragment_inapp_notifications.*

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

        viewModel.fetchAllNotifications()
    }

}