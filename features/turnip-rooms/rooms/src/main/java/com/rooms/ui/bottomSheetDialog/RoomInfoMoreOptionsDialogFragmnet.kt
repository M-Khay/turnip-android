package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.network.data.roomdetails.RegistrationState
import com.rooms.ui.room.container.RoomDetailsContainerFragmentDirections
import com.rooms.ui.room.info.RoomInfoFragment
import kotlinx.android.synthetic.main.bottomsheet_room_info_more_options.*

class RoomInfoMoreOptionsDialogFragment : BottomSheetDialogFragment(),
    ConfirmationDialogFragment.PositiveNegativeConfirmationListener {
    interface MoreOptionsCallbackListener {
        fun endRegistration()
        fun showAllEntries()
    }

    private var listener: MoreOptionsCallbackListener? = null

    companion object {
        private val ENTRIES_COUNT: String = "entries_count"
        private val REGISTRATION_STATE: String = "registration_state"

        fun newInstance(
            listener: MoreOptionsCallbackListener?,
            registrationState: String?,
            totalEntries: Int?
        ): RoomInfoMoreOptionsDialogFragment =
            RoomInfoMoreOptionsDialogFragment().apply {
                this.listener = listener
                Bundle().apply {
                    putString(REGISTRATION_STATE, registrationState)
                    putInt(ENTRIES_COUNT, totalEntries ?: 0)
                }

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
        val registrationState = arguments?.getString(REGISTRATION_STATE)
        val totalEntries = arguments?.getInt(ENTRIES_COUNT)
        totalEntries?.let {
            all_entries.text = resources.getString(R.string.all_entries_text_with_count, it)
        }
        if (registrationState == RegistrationState.INACTIVE.value) {
            end_registration.visibility = View.GONE
        }

        all_entries.setOnClickListener {
/*            Toast.makeText(
                requireContext(),
                resources.getString(R.string.view_all_entries_toast_message),
                Toast.LENGTH_SHORT
            ).show()*/
            (parentFragment as? RoomInfoFragment)?.launchRoomRegistrationDetails()
            dismiss()
        }

        end_registration.setOnClickListener {
            val data = ConfirmationDialogFragment.ConfirmationDialogData(
                resources.getString(R.string.end_registration_with_elipses_text),
                resources.getString(R.string.end_registration_desc_text),
                resources.getString(R.string.end_now_text),
                resources.getString(R.string.cancel_text)
            )
            ConfirmationDialogFragment.newInstance(this, data)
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