package gg.turnip.streamer.utils

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.content.Context
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import gg.turnip.streamer.R
import gg.turnip.streamer.data.TurnipToastModel
import java.util.concurrent.LinkedBlockingQueue


class ToastUtil {

    private val chatsToastQueue = LinkedBlockingQueue<TurnipToastModel>()
    private var turnipToastShowing: Boolean = false

    private val synchronizatiionObject =  emptyArray<Any>()
    companion object {
        private var turnipToastView: View? = null

    }

    fun showTurnipToastForChats(context: Context, message: TurnipToastModel) {

        synchronized(synchronizatiionObject) {
            chatsToastQueue.add(message)
            try {
                addTurnipToastViewToWindow(context)
            } catch (exception: Exception) {
                // DO nothing
            }
            if (turnipToastShowing.not()) {
                turnipToastShowing = true
                applyTurnipToastView(chatsToastQueue.remove())
            }
        }
    }


    private fun addTurnipToastViewToWindow(context: Context) {
        if (turnipToastView == null) {
            val isPortrait =
                context.resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT
            turnipToastView =
                LayoutInflater.from(context)
                    .inflate(
                        if (isPortrait) R.layout.custom_toast_while_streaming_portrait else R.layout.custom_toast_while_streaming,
                        null
                    )
            val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            val LAYOUT_FLAG = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
            } else {
                WindowManager.LayoutParams.TYPE_PHONE;
            }
            val params = turnipToastViewParams(LAYOUT_FLAG)

            Handler(Looper.getMainLooper()).post {
                try {
                    windowManager.addView(turnipToastView, params)
                } catch (e: Exception) {

                }
                turnipToastView?.visibility = View.GONE
            }
        }

    }

    private fun applyTurnipToastView(message: TurnipToastModel) {
        Handler(Looper.getMainLooper()).post {
            (turnipToastView?.findViewById<TextView>(R.id.toastText))?.text = message.message
            turnipToastView?.visibility = View.VISIBLE
        }

        Handler(Looper.getMainLooper()).postDelayed({
            onToastMessageDurationCompleted()
        }, 3000)
    }


    private fun onToastMessageDurationCompleted() {
        if (chatsToastQueue.isNotEmpty()) {
            applyTurnipToastView(chatsToastQueue.remove())
        } else {
            turnipToastView?.visibility = View.GONE
            turnipToastShowing = false
//            turnipToastView = null
        }
    }

    private fun turnipToastViewParams(flag: Int) = WindowManager.LayoutParams(
        WindowManager.LayoutParams.MATCH_PARENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        flag,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
        PixelFormat.TRANSLUCENT
    ).apply {
        gravity =
            Gravity.CENTER_HORIZONTAL or Gravity.TOP or Gravity.HORIZONTAL_GRAVITY_MASK
        x = 0
        y = 80
    }


    fun viewGoneAnimator(view: View) {
        view.animate()
            .alpha(0f)
            .setDuration(500)
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator?) {
                    view.visibility = View.GONE
                    turnipToastShowing = false
                    turnipToastView = null
                }
            })
    }

    fun viewVisibleAnimator(view: View) {
        view.animate()
            .alpha(1f)
            .setDuration(1000)
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator?) {
                    view.visibility = View.VISIBLE
                }
            })
    }
}