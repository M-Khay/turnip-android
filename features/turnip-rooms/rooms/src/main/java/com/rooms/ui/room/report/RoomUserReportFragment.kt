package com.rooms.ui.room.report

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.example.rooms_ui.R
import com.rooms.network.reportUser.ReportUserRequest
import com.rooms.ui.room.donation.SendDonationFragment
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.fragment_report_room_user.*

class RoomUserReportFragment : DialogFragment() {
    private val viewModel: RoomUserReportViewModel by viewModels()

    private val binding : FragmentRoomFilesListBindings by viewBinding(FragmentRoomFilesListBindings::bind)


    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT));

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_report_room_user, container, false)

    }



    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        wireObserver()
        super.onViewCreated(view, savedInstanceState)
        val roomId = arguments?.getString(ROOM_ID) ?: ""
        val memberId = arguments?.getString(MEMBER_ID) ?: ""
        val reportUserRequest =
            arguments?.getParcelable<ReportUserRequest>(REPORT_USER_REQEST) ?: ReportUserRequest("")

        viewModel.reportUser(reportUserRequest, roomId, memberId, requireContext())
    }

    private fun wireObserver() {
        viewModel.reportUserResponse.observe(viewLifecycleOwner, Observer {
            when (it) {
                is Loading -> {
                    loading_view.visibility = View.VISIBLE
                    report_success_subtitle_tv.visibility = View.GONE
                    report_success_tv.visibility = View.GONE
                    report_success_iv.visibility = View.GONE
                }
                is Success<Any> -> {
                    loading_view.visibility = View.GONE
                    report_success_subtitle_tv.visibility = View.VISIBLE
                    report_success_tv.visibility = View.VISIBLE
                    report_success_iv.visibility = View.VISIBLE
                    Handler(Looper.getMainLooper()).postDelayed({
                        dismiss()
                    }, 3000)
                }
                else -> {
                    loading_view.visibility = View.GONE
                    report_success_subtitle_tv.visibility = View.VISIBLE
                    report_success_tv.visibility = View.VISIBLE
                    report_success_iv.visibility = View.VISIBLE
                    Handler(Looper.getMainLooper()).postDelayed({
                        dismiss()
                    }, 3000)
                }
            }
        })
    }

    companion object {
        val ROOM_ID = "rooom_id"
        val MEMBER_ID = "member_id"
        val REPORT_USER_REQEST = "report_user_request"

        @JvmStatic
        fun newInstance(
            roomUserReportRequest: ReportUserRequest,
            roomId: String,
            memberId: String
        ) =
            RoomUserReportFragment().apply {
                arguments = Bundle().apply {
                    putString(ROOM_ID, roomId)
                    putString(MEMBER_ID, memberId)
                    putParcelable(REPORT_USER_REQEST, roomUserReportRequest)
                }
            }
    }
}