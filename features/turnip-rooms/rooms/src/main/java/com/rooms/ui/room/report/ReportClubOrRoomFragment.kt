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
import com.example.rooms_ui.databinding.FragmentReportRoomUserBinding
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding

class ReportClubOrRoomFragment : DialogFragment() {

    private val binding : FragmentReportRoomUserBinding by viewBinding(FragmentReportRoomUserBinding::bind)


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
        return binding.root

    }



    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
//        val roomId = arguments?.getString(ROOM_ID) ?: ""
//        val memberId = arguments?.getString(MEMBER_ID) ?: ""
//        val reportUserRequest =
//            arguments?.getParcelable<ReportUserRequest>(REPORT_USER_REQEST) ?: ReportUserRequest("")
//
//        viewModel.reportUser(reportUserRequest, roomId, memberId, requireContext())
        binding.loadingView.visibility = View.VISIBLE
        binding.reportSuccessSubtitleTv.visibility = View.GONE
        binding.reportSuccessTv.visibility = View.GONE
        binding.reportSuccessIv.visibility = View.GONE

        Handler(Looper.getMainLooper()).postDelayed({
            binding.loadingView.visibility = View.GONE
        binding.reportSuccessSubtitleTv.visibility = View.VISIBLE
        binding.reportSuccessTv.visibility = View.VISIBLE
        binding.reportSuccessIv.visibility = View.VISIBLE
        }, 500)
        Handler(Looper.getMainLooper()).postDelayed({
            dismiss()
        }, 3000)
    }

    companion object {

        @JvmStatic
        fun newInstance(

        ) =
            ReportClubOrRoomFragment()
    }
}