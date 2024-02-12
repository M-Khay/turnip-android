package com.rooms.ui.room.report

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import kotlinx.android.synthetic.main.bottomsheet_report_user.*

const val CLUB_ID = "club_id"
class ReportRoomOrClubBottomSheet : BottomSheetDialogFragment() {

    interface ReportRoomOrClubBottomsheetListener{
        fun reportRoomOrClub()
    }
    var listener : ReportRoomOrClubBottomsheetListener? = null

    private val binding : FragmentRoomFilesListBindings by viewBinding(FragmentRoomFilesListBindings::bind)

    companion object {
        fun newInstance(reportRoomOrClubBottomsheetListener: ReportRoomOrClubBottomsheetListener)=  ReportRoomOrClubBottomSheet().apply {
            listener = reportRoomOrClubBottomsheetListener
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
        return inflater.inflate(R.layout.bottomsheet_report_user, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireListeners()
        report_desc.addTextChangedListener(textWatcher)

    }

    private fun wireListeners() {
        report_cancel.setOnClickListener {
            dismiss()
        }

        report_submit.setOnClickListener {
            if(report_desc.text.toString()!="") {
                    listener?.reportRoomOrClub()
                dismiss()
            }
        }
    }

    private val textWatcher = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
        }

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            if(report_desc.text.toString()!=""){
                report_submit.background = resources.getDrawable(R.drawable.background_rounded_corner_white_16dp)
                report_submit.setTextColor(resources.getColor(R.color.turnipGreyDarkest))
                report_submit.isClickable = true
            }else{
                report_submit.background = resources.getDrawable(R.drawable.background_rounded_corner_gray_black_16dp)
                report_submit.setTextColor(resources.getColor(R.color.turnipGreyMedium))
                report_submit.isClickable = false
            }
        }

        override fun afterTextChanged(s: Editable?) {

        }

    }


}