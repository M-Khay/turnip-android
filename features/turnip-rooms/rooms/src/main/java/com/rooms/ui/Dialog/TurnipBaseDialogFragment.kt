package com.rooms.ui.Dialog

import android.content.res.Resources
import android.graphics.Rect
import android.view.Gravity
import android.view.ViewGroup
import android.view.WindowManager
import androidx.fragment.app.DialogFragment


open class TurnipBaseDialogFragment: DialogFragment() {

    fun DialogFragment.setWidthAndHeightPercent(widthPercentage: Int) {

        val widthPercentage = widthPercentage.toFloat() / 100
//        val heightPercentage = heightPercentage.toFloat() / 100
        val dm = Resources.getSystem().displayMetrics
        val rect = dm.run { Rect(0, 0, widthPixels, heightPixels) }
        val percentWidth = rect.width() * widthPercentage
//        val percentHeight = rect.height() * heightPercentage
        dialog?.window?.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT)
    }

    fun DialogFragment.setPosition(distanceX:Int?, distanceY:Int?) {
        dialog!!.window!!.setGravity(Gravity.CENTER_HORIZONTAL or Gravity.TOP)
        val p = dialog!!.window!!.attributes
        if (distanceY != null) {
            p.y = distanceY
        }
        if (distanceX != null) {
            p.x = distanceX
        }
        dialog?.window?.attributes = p;
    }

    /**
     * Call this method (in onActivityCreated or later)
     * to make the dialog near-full screen.
     */
    fun DialogFragment.setFullScreen() {
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }
}