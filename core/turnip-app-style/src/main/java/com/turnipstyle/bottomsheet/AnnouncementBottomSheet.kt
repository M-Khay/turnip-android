package com.turnipstyle.bottomsheet

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.text.htmlEncode
import com.example.turnip_app_style.R
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class AnnouncementBottomSheet(val announcementText : String, val announcementTitle : String?) : BottomSheetDialogFragment() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = BottomSheetDialog(requireContext(), theme)
        dialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED
        return dialog
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_announcement,container,false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val text = announcementText.replace("newLine","\n")
        view.findViewById<TextView>(R.id.announcement_text).text = text
        view.findViewById<TextView>(R.id.announcement_title).text = announcementTitle ?: getString(R.string.attention)
        view.findViewById<View>(R.id.button).setOnClickListener { dismiss() }
    }

    companion object {
        fun newInstance(announcementText: String, announcementTitle : String?) : AnnouncementBottomSheet{
            return AnnouncementBottomSheet(announcementText,announcementTitle)
        }
    }

}