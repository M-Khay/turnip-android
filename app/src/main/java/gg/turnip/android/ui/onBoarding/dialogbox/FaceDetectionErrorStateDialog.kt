package gg.turnip.android.ui.onBoarding.dialogbox

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.View
import android.view.Window
import android.widget.ImageView
import android.widget.TextView
import com.rooms.ui.views.listeners.TurnipSingleClickListener
import gg.turnip.android.R
import gg.turnip.android.util.AnalyticsConstants.TRACK_VIEW_ERROR_MESSAGE_TOAST
import gg.turnip.android.util.MainAppModuleEventTracker
import gg.turnip.auth.util.AuthPrefsUtil

class FaceDetectionErrorStateDialog(val activity: Activity) {

    fun showDialog(isMultipleFaces : Boolean, functionToCall : () -> Unit) {
        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setContentView(R.layout.face_error_state_dialog_fragment)
        trackViewErrorMessage(if(isMultipleFaces) "dp_multiface_found" else "dp_noface_found")
        if (isMultipleFaces) {
            dialog.findViewById<TextView>(R.id.title).text = activity.getString(R.string.multiple_faces_found)
            dialog.findViewById<ImageView>(R.id.error_image).setImageResource(R.drawable.multiple_faces)
            dialog.findViewById<TextView>(R.id.error_desc_text).text = activity.getString(R.string.multiple_faces_desc)
        }

        dialog.findViewById<TextView>(R.id.error_cta).setOnClickListener(object : TurnipSingleClickListener() {
            override fun performClick(v: View?) {
                dialog.dismiss()
                functionToCall.invoke()
            }
        })
        dialog.show()
    }
    
    
    fun trackViewErrorMessage(errorType:String) {
        val eventName = TRACK_VIEW_ERROR_MESSAGE_TOAST
        
        val extraProperties = mutableMapOf<String, String>().apply {
            put("error_type",errorType)
            put("timestamp",(System.currentTimeMillis()/1000).toString())
            put("userid", AuthPrefsUtil.getUserId())
        }
        MainAppModuleEventTracker(activity).trackViewEvent(
            eventName,
            extraProperties
        )
    }
    
}
