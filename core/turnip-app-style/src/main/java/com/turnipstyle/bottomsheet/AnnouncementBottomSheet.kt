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
import com.turnipstyle.data.AnnouncementType
import com.turnipstyle.util.RandomUtils

class AnnouncementBottomSheet(private val announcementText : String,
                              private val announcementTitle : String?,
                              private val type : String?) : BottomSheetDialogFragment() {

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
        val text = getAnnouncementText()
        view.findViewById<TextView>(R.id.announcement_text).text = text
        view.findViewById<TextView>(R.id.announcement_title).text = announcementTitle ?: getString(R.string.attention)
        val actionButton = view.findViewById<View>(R.id.button) as TextView
        actionButton.setOnClickListener {
            onActionClicked()
        }
        actionButton.text = getActionText()

    }

    private fun getAnnouncementText(): String {
        return when(type) {
            AnnouncementType.UPDATE_IN_APP.name -> {
                getString(R.string.update_mandatory)
            }
            AnnouncementType.UPDATE_PLAYSTORE.name -> {
                getString(R.string.update_optional)
            }

            else -> announcementText.replace("newLine","\n")
        }
    }

    private fun getActionText(): String {
        return when (type) {
            AnnouncementType.UPDATE_IN_APP.name -> {
                getString(R.string.update_app)
            }
            AnnouncementType.UPDATE_PLAYSTORE.name -> {
                getString(R.string.update_app)
            }
            else -> {
                getString(R.string.got_it)
            }
        }
    }

    private fun onActionClicked() {
        when (type) {
            AnnouncementType.UPDATE_PLAYSTORE.name -> {
                RandomUtils.openPlayStore(requireContext())
                //dismiss()
            }
            AnnouncementType.UPDATE_IN_APP.name -> {
            }
            else -> {
                dismiss()
            }
        }
    }

    companion object {
        fun newInstance(announcementText: String, announcementTitle : String?, type: String?) : AnnouncementBottomSheet{
            return AnnouncementBottomSheet(announcementText,announcementTitle,type)
        }
    }

}