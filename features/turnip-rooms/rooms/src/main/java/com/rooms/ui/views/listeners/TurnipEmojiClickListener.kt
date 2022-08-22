package com.rooms.ui.views.listeners

import android.os.SystemClock
import android.view.View
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.chat.ui.interfaces.OnEmojiReactionClickListener

abstract class TurnipEmojiClickListener @JvmOverloads constructor(private var defaultInterval: Int = 1000) :
    OnEmojiReactionClickListener {
    private var lastTimeClicked: Long = 0

    abstract fun performEmojiClick( view: View?,
                                    position: Int,
                                    message: RoomChatMessage?,
                                    reactionKey: String?)

    override fun onEmojiReactionClick(
        view: View?,
        position: Int,
        message: RoomChatMessage?,
        reactionKey: String?
    ) {
        if (SystemClock.elapsedRealtime() - lastTimeClicked < defaultInterval) {
            return
        }
        lastTimeClicked = SystemClock.elapsedRealtime()
        performEmojiClick(view,position,message,reactionKey)
    }
}