package com.rooms.ui.views.listeners

import android.os.Handler
import android.os.Looper
import android.view.View
import gg.turnip.chat.ui.interfaces.OnItemClickListener

abstract class TurnipDoubleClickListener<T> : OnItemClickListener<T> {

    var timeOfLastTouch: Long = 0
    var doubleTapDetected: Boolean = false
    var tapDetected: Boolean = false

    abstract fun onSingleClickListener(view: View, position: Int, data: T)
    abstract fun onDoubleClickListener(view: View, position: Int, data: T)
    override fun onItemClick(view: View?, position: Int, data: T) {

        val currentTime = System.currentTimeMillis()
        if (timeOfLastTouch + 300 < currentTime) {
            timeOfLastTouch = System.currentTimeMillis()
        } else {
            if (!doubleTapDetected) {
                doubleTapDetected = true
                // double tap detected
                view?.let {
                    onDoubleClickListener(view, position, data)
                }
            }
//            onReactionLikeClicked(data)
        }
        var handler: Handler? = Looper.myLooper()?.let { Handler(it) }
        var runnable: Runnable = Runnable {
            if (doubleTapDetected.not()) {
                // single tap detected
                view?.let {
                    onSingleClickListener(view, position, data)
                }
//                onChatItemSingleClicked(view, data)
            }
            doubleTapDetected = false
            tapDetected = false
        }
        if (tapDetected.not()) {
            tapDetected = true
            handler?.postDelayed(runnable, 300)
        }
//        else {
//            tapDetected = false
//        }
    }
}