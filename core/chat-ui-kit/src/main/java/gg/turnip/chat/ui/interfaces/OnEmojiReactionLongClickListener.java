package gg.turnip.chat.ui.interfaces;

import android.view.View;

import gg.turnip.chat.ui.data.RoomChatMessage;


/**
 * Interface definition for a callback to be invoked when a emoji is clicked.
 */
public interface OnEmojiReactionLongClickListener {
    /**
     * Called when a view has been clicked.
     *
     * @param view The view that was clicked.
     * @param position The position that was clicked.
     * @param message The message that was clicked.
     * @param reactionKey The reaction key that was clicked.
     */
    void onEmojiReactionLongClick(View view, int position, RoomChatMessage message, String reactionKey);
}
