package com.rooms.ui.club.setting

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.fragment.app.DialogFragment
import com.example.rooms_ui.R

class ClubAdminDialogFragment : DialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_notification_club_admin, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dialog?.window?.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog?.window?.let {
            it.setGravity(Gravity.TOP)
            val params: WindowManager.LayoutParams = it.attributes
            it.attributes = params
        }

        view.findViewById<View>(R.id.got_it_cta).setOnClickListener {
            dismiss()
        }
        view.findViewById<View>(R.id.learn_cta).setOnClickListener {
            activity?.supportFragmentManager?.let {
                AdminInfoBottomSheet.newInstance().show(it,"admin_info_sheet")
            }
            dismiss()
        }
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    }

    companion object {
        fun newInstance() : ClubAdminDialogFragment {
            return ClubAdminDialogFragment()
        }
    }

}