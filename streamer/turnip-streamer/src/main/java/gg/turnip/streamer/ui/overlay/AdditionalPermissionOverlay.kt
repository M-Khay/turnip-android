package gg.turnip.streamer.ui.overlay

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import gg.turnip.streamer.R

class AdditionalPermissionOverlay(val context: Context) {

    private var view: View? = null
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

    private fun viewInitialParams(flag: Int) = WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        flag,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
        PixelFormat.TRANSLUCENT
    ).apply {
        gravity =
            Gravity.BOTTOM //Initially view will be added to top-left corner
        x = 0
        y = 200

    }


    fun showAdditionalPermissionOverlayView(){
        view = LayoutInflater.from(context).inflate(R.layout.additional_permission_overlay_view, null)

        var LAYOUT_FLAG: Int? = null

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            LAYOUT_FLAG = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            LAYOUT_FLAG = WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = viewInitialParams(LAYOUT_FLAG)
        windowManager.addView(view, params)


    }

    fun destroyAdditionalPermissionView(){
        windowManager.removeView(view)
    }

}