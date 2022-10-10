package gg.turnip.chat.ui.viewholder;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.ViewDataBinding;
import androidx.recyclerview.widget.RecyclerView;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import gg.turnip.chat.ui.data.RoomChatMessage;
import gg.turnip.chat.ui.util.DateUtils;
import gg.turnip.chat.util.MessageCommonUtil;

public abstract class MessageViewHolder extends RecyclerView.ViewHolder {
    protected ViewDataBinding binding;
    protected Map<String, View> clickableViewMap = new ConcurrentHashMap<>();
    private boolean isNewDate = false;
    private boolean isPreviousMine = false;
    private boolean isShowProfile = true;
    private boolean highlightMessage = false;

    /**
     * Constructor
     *
     * @param view View to be displayed.
     */
    public MessageViewHolder(View view) {
        super(view);
    }

    MessageViewHolder(@NonNull ViewDataBinding binding) {
        super(binding.getRoot());
        this.binding = binding;
    }

    public void setHighlightMessage() {
        highlightMessage = true;
    }

    public boolean isHighlightMessage(){ return highlightMessage; }

    public void resetHighlightMessage() {
        highlightMessage =false;
    }
    public void onBindViewHolder(@Nullable RoomChatMessage prevMessage, @NonNull RoomChatMessage message) {
        onBindViewHolder(prevMessage, message, message.getReplyToMessage());
    }

    public void onBindViewHolder(@Nullable RoomChatMessage prevMessage, @NonNull RoomChatMessage message, @Nullable RoomChatMessage replyToMessage) {
        if (prevMessage != null) {
            this.isNewDate = !DateUtils.hasSameDate(message.getServerTimestamp(), prevMessage.getServerTimestamp());
        } else {
            this.isNewDate = true;
        }

//      this.isMine = MessageUtils.isMine(message);
        this.isPreviousMine =  MessageCommonUtil.isPreviousMessageMine(prevMessage,message);;
        this.isShowProfile = !isPreviousMine;
        message.setPreviousMine(isPreviousMine);
//        message.setHighlightMessage(highlightMessage);
        bind(message, replyToMessage);
        if (binding != null) {
            binding.executePendingBindings();
            binding.getRoot().requestLayout();
        }
    }

//    /**
//     * Sets the information of the message to highlight.
//     *
//     * @param highlightInfo The information of the message to highlight.
//     * @since 2.1.0
//     */
//    public void setHighlightInfo(@Nullable HighlightMessageInfo highlightInfo) {
//        this.highlight = highlightInfo;
//    }

    /**
     * Return whether a day has passed since the previous message was created.
     *
     * @return <code>true</code> if a day has passed since the previous message was created ,
     * <code>false</code> otherwise.
     */
    protected boolean isNewDate() {
        return isNewDate;
    }

    /**
     * Return whether the profile is visible or not.
     *
     * @return <code>true</code> if the profile is visible, <code>false</code> otherwise.
     */
    protected boolean isShowProfile() {
        return isShowProfile;
    }

    /**
     * Called whether the message is from the current user.
     *
     * @return <code>true</code> if the message is from the current user, <code>false</code> otherwise.
     */
    protected boolean isPreviousMine() {
        return isPreviousMine;
    }

    /**
     * Binds as item view and data.
     *
//     * @param channel Channel used for as item view.
     * @param message Message used for as item view.
//     * @param messageGroupType The type of message group UI.
     * @since 1.2.1
     */
    public void bind( @NonNull RoomChatMessage message) {

        //TODO: remove this signature method
    }

    public void bind( @NonNull RoomChatMessage message, @Nullable RoomChatMessage replyToMessage) {
        bind(message);
    }

    /**
     * Returns a Map containing views to register a click event with an identifier.
     *
     * @return A Map containing views to register a click event with an identifier.
     * @since 2.2.0
     */
    abstract public Map<String, View> getClickableViewMap();
}

