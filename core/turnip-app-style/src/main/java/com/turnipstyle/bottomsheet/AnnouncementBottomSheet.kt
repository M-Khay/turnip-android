package com.turnipstyle.bottomsheet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.example.turnip_app_style.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class AnnouncementBottomSheet(val announcementText : String) : BottomSheetDialogFragment() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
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
        view.findViewById<TextView>(R.id.announcement_text).text = announcementText
        view.findViewById<View>(R.id.button).setOnClickListener { dismiss() }
    }

    companion object {
        fun newInstance(announcementText: String) : AnnouncementBottomSheet{
            return AnnouncementBottomSheet(announcementText)
        }
    }

}