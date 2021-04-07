package com.rooms.ui.club.setting

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.DisplayMetrics
import android.view.*
import androidx.fragment.app.DialogFragment
import com.example.rooms_ui.R
import kotlinx.android.synthetic.main.dialog_notification_club_admin.*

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
        dialog?.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);


/*        val displayMetrics: DisplayMetrics = requireContext().resources.displayMetrics
        val dpWidth = displayMetrics.widthPixels*/


        dialog?.window?.let {
            it.setGravity(Gravity.TOP)
            val params: WindowManager.LayoutParams = it.attributes
            it.attributes = params
        }

        got_it_cta.setOnClickListener {
            dismiss()
        }
        learn_cta.setOnClickListener {
            activity?.supportFragmentManager?.let {
                AdminInfoBottomSheet.newInstance().show(it,"admin_info_sheet")
            }
            dismiss()
        }
    }

    companion object {
        fun newInstance() : ClubAdminDialogFragment {
            return ClubAdminDialogFragment()
        }
    }

}