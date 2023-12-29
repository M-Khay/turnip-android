package com.rooms.ui.zap.invite

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.View
import android.view.Window
import com.example.rooms_ui.R
import com.rooms.ui.views.listeners.TurnipSingleClickListener
import kotlinx.android.synthetic.main.invite_all_confirmation_dialog.*

class InviteAllConfirmationDialog(val context: Context) {

    interface InviteAllConfirmationDialogListener {
        fun onInviteAllButtonClicked()
        fun onCancelButtonClicked()

    }

    fun showDialog( inviteAllConfirmationDialogListener : InviteAllConfirmationDialogListener) {
        val dialog = Dialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.invite_all_confirmation_dialog)
        dialog.inviteAll.setOnClickListener(object : TurnipSingleClickListener() {
            override fun performClick(v: View?) {
                inviteAllConfirmationDialogListener.onInviteAllButtonClicked()
                dialog.dismiss()
            }
        })

        dialog.cancel.setOnClickListener {
            inviteAllConfirmationDialogListener.onCancelButtonClicked()

            dialog.cancel()
        }
        dialog.show()
    }

}