package gg.turnip.chat.ui.viewholder;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.databinding.DataBindingUtil;

import gg.turnip.chat.ui.R;
import gg.turnip.chat.ui.data.RoomChatMessage;

/**
 * A Factory manages a type of messages.
 */
public class MessageViewHolderFactory {
    public static MessageViewHolder createViewHolder(@NonNull LayoutInflater inflater,
                                                     @NonNull ViewGroup parent,
                                                     MessageType viewType) {
        MessageViewHolder holder;
        switch (viewType) {
            case VIEW_TYPE_USER_MESSAGE_ME:
//                holder = new MyUserMessageViewHolder(DataBindingUtil.inflate(inflater, R.layout.sb_view_my_user_message, parent, false));
//                break;
            case VIEW_TYPE_USER_MESSAGE_OTHER:
            case VIEW_TYPE_USER_MESSAGE_OTHER_WITH_REPLY:
                holder = new OtherUserMessageViewHolder(DataBindingUtil.inflate(inflater, R.layout.sb_view_other_user_message, parent, false));
                break;
            case VIEW_TYPE_FILE_MESSAGE_ME:
                holder = new MyFileMessageViewHolder(DataBindingUtil.inflate(inflater, R.layout.sb_view_my_file_message, parent, false));
                break;
            case VIEW_TYPE_FILE_MESSAGE_OTHER:
            case VIEW_TYPE_FILE_MESSAGE_OTHER_WITH_REPLY:
                holder = new OtherFileMessageViewHolder(DataBindingUtil.inflate(inflater, R.layout.sb_view_other_file_message, parent, false));
                break;
            case VIEW_TYPE_FILE_MESSAGE_IMAGE_ME:
                holder = new MyImageMessageViewHolder(DataBindingUtil.inflate(inflater, R.layout.sb_view_my_file_image_message, parent, false));
                break;
            case VIEW_TYPE_FILE_MESSAGE_IMAGE_OTHER:
            case VIEW_TYPE_FILE_MESSAGE_IMAGE_OTHER_WITH_REPLY:
                holder = new OtherImageMessageViewHolder(DataBindingUtil.inflate(inflater, R.layout.sb_view_other_file_image_message, parent, false));
                break;
            case VIEW_TYPE_POLL_SUMMARY:
                holder = new PollSummaryMessageViewHolder(DataBindingUtil.inflate(inflater, R.layout.sb_view_poll_summary_message, parent, false));
                break;
            case VIEW_TYPE_FILE_MESSAGE_VIDEO_ME:
                holder = new MyVideoFileMessageViewHolder(DataBindingUtil.inflate(inflater, R.layout.sb_view_my_file_video_message, parent, false));
                break;
            case VIEW_TYPE_FILE_MESSAGE_VIDEO_OTHER:
            case VIEW_TYPE_FILE_MESSAGE_VIDEO_OTHER_WITH_REPLY:
                holder = new OtherVideoFileMessageViewHolder(DataBindingUtil.inflate(inflater, R.layout.sb_view_other_file_video_message, parent, false));
                break;
//            case VIEW_TYPE_TIME_LINE:
//                holder = new TimelineViewHolder(DataBindingUtil.inflate(inflater, R.layout.sb_view_time_line_message, parent, false), false);
//                break;
//            case VIEW_TYPE_ADMIN_MESSAGE:
//                holder = new AdminMessageViewHolder(DataBindingUtil.inflate(inflater, R.layout.sb_view_admin_message, parent, false), false);
//                break;
            default:
                // unknown message type
                    holder = new UnknownMessageViewHolder(DataBindingUtil.inflate(inflater, R.layout.sb_view_unknown_message_type, parent, false));
        }
        return holder;
    }

    /**
     * Return the type of message as an integer.
     *
     * @param message Message to know the type.
     * @return Type of message as an integer.
     */
    public static int getViewType(@NonNull RoomChatMessage message) {
        return getMessageType(message).value;
    }

    /**
     * Return the type of message as {@link MessageType}.
     *
     * @param message Message to know the type.
     * @return Type of message as {@link MessageType}.
     */
    public static MessageType getMessageType(@NonNull RoomChatMessage message) {
        MessageType type = MessageType.VIEW_TYPE_UNKNOWN_MESSAGE_OTHER;


        switch (MessageType.from(message.getType())) {
            case VIEW_TYPE_USER_MESSAGE_ME:
            case VIEW_TYPE_USER_MESSAGE_OTHER:
                type = (message.getReplyToMessageId() != null) ?
                        MessageType.VIEW_TYPE_USER_MESSAGE_OTHER_WITH_REPLY : MessageType.VIEW_TYPE_USER_MESSAGE_OTHER;
                break;

            case VIEW_TYPE_FILE_MESSAGE_ME:
            case VIEW_TYPE_FILE_MESSAGE_OTHER:
                type = (message.getReplyToMessageId() != null) ?
                        MessageType.VIEW_TYPE_FILE_MESSAGE_OTHER_WITH_REPLY : MessageType.VIEW_TYPE_FILE_MESSAGE_OTHER;
                break;
            case VIEW_TYPE_FILE_MESSAGE_IMAGE_ME:
            case VIEW_TYPE_FILE_MESSAGE_IMAGE_OTHER:
                type = (message.getReplyToMessageId() != null) ?
                        MessageType.VIEW_TYPE_FILE_MESSAGE_IMAGE_OTHER_WITH_REPLY : MessageType.VIEW_TYPE_FILE_MESSAGE_IMAGE_OTHER;
                break;
            case VIEW_TYPE_POLL_SUMMARY:
                type = MessageType.VIEW_TYPE_POLL_SUMMARY;
                break;
            case VIEW_TYPE_FILE_MESSAGE_VIDEO_ME:
            case VIEW_TYPE_FILE_MESSAGE_VIDEO_OTHER:
                type = (message.getReplyToMessageId() != null) ?
                        MessageType.VIEW_TYPE_FILE_MESSAGE_VIDEO_OTHER_WITH_REPLY : MessageType.VIEW_TYPE_FILE_MESSAGE_VIDEO_OTHER;
                break;
            case VIEW_TYPE_ADMIN_MESSAGE:
                break;
            case VIEW_TYPE_TIME_LINE:
                break;
            case VIEW_TYPE_UNKNOWN_MESSAGE_ME:
                break;
            case VIEW_TYPE_UNKNOWN_MESSAGE_OTHER:
                break;
            default:
              type = MessageType.VIEW_TYPE_UNKNOWN_MESSAGE_OTHER;
        }

        return type;
    }
}
