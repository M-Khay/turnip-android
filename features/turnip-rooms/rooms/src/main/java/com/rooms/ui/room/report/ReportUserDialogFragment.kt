package com.rooms.ui.room.report

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.BottomsheetReportUserBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.ui.room.details.RoomAudioLobbyFragment
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding

const val USER_ID = "AUDIO_SOURCE"

class ReportUserDialogFragment : BottomSheetDialogFragment() {

    private val binding : BottomsheetReportUserBinding by viewBinding(BottomsheetReportUserBinding::bind)


    companion object {
        fun newInstance(userId: String): ReportUserDialogFragment =
            ReportUserDialogFragment().apply {
                arguments = Bundle().apply {
                    putString(USER_ID, userId)
                }
            }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.TurnipTransparentBottomSheetDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireListeners()
        binding.reportDesc.addTextChangedListener(textWatcher)

    }

    private fun wireListeners() {
        binding.reportCancel.setOnClickListener {
            dismiss()
        }

        binding.reportSubmit.setOnClickListener {
            if(binding.reportDesc.text.toString()!="") {
                arguments?.getString(USER_ID)?.let {
                    (parentFragment as? RoomAudioLobbyFragment)?.sendUserReport(
                        it,
                        binding.reportDesc.text.toString()
                    )
                }
                dismiss()
            }
        }
    }

    private val textWatcher = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
        }

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            if(binding.reportDesc.text.toString()!=""){
                binding.reportSubmit.background = resources.getDrawable(R.drawable.background_rounded_corner_white_16dp)
                binding.reportSubmit.setTextColor(resources.getColor(R.color.turnipGreyDarkest))
                binding.reportSubmit.isClickable = true
            }else{
                binding.reportSubmit.background = resources.getDrawable(R.drawable.background_rounded_corner_gray_black_16dp)
                binding.reportSubmit.setTextColor(resources.getColor(R.color.turnipGreyMedium))
                binding.reportSubmit.isClickable = false
            }
        }

        override fun afterTextChanged(s: Editable?) {

        }

    }


}