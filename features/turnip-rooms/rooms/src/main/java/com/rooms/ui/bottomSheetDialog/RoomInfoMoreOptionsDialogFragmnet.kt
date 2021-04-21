package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.network.data.roomdetails.RegistrationState
import kotlinx.android.synthetic.main.bottomsheet_room_info_more_options.*

class RoomInfoMoreOptionsDialogFragment : BottomSheetDialogFragment(),
    ConfirmationDialogFragment.PositiveNegativeConfirmationListener {
    interface MoreOptionsCallbackListener {
        fun endRegistration()
        fun showAllEntries()
    }

    private var listener: MoreOptionsCallbackListener? = null
    private var registrationState: String? = null

    companion object {
        fun newInstance(
            listener: MoreOptionsCallbackListener?,
            registrationState: String?
        ): RoomInfoMoreOptionsDialogFragment =
            RoomInfoMoreOptionsDialogFragment().apply {
                this.listener = listener
                this.registrationState = registrationState
            }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.MyBottomSheetDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_room_info_more_options, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (registrationState == RegistrationState.INACTIVE.value) {
            end_registration.visibility = View.GONE
        }

        all_entries.setOnClickListener {
            listener?.showAllEntries()
            dismiss()
        }

        end_registration.setOnClickListener {
            val data = ConfirmationDialogFragment.ConfirmationDialogData(resources.getString(R.string.end_registration_with_elipses_text),
                resources.getString(R.string.end_registration_desc_text),
                resources.getString(R.string.end_now_text),
                resources.getString(R.string.cancel_text))
            ConfirmationDialogFragment.newInstance(this,data)
                .show(childFragmentManager, tag)
        }
    }

    override fun onPositiveButtonClicked() {
        listener?.endRegistration()
        dismiss()
    }

    override fun onNegativeButtonClicked() {
    }

}