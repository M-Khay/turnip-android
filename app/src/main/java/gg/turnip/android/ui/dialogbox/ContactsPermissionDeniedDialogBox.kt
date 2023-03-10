package gg.turnip.android.ui.dialogbox

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Window
import android.widget.ImageView
import android.widget.TextView
import gg.turnip.android.R

class ContactsPermissionDeniedDialogBox(val context: Context) {

    interface ContactPermissionDialogBoxListener{
        fun onPositiveButtonClicked()
        fun onNegativeButtonClicked()
    }
    fun showDialog(contactPermissionDialogBoxListener: ContactPermissionDialogBoxListener) {
        val dialog = Dialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.contact_permission_denied_dialog_box)
        val cta = dialog.findViewById(R.id.contact_permission_ask_again) as TextView
        val cancel = dialog.findViewById(R.id.contact_permission_cancel) as TextView
        cta.setOnClickListener {
            contactPermissionDialogBoxListener?.onPositiveButtonClicked()
            dialog.dismiss()
        }
        cancel.setOnClickListener {
            contactPermissionDialogBoxListener?.onNegativeButtonClicked()
            dialog.dismiss()
        }
        dialog.show()
    }

}