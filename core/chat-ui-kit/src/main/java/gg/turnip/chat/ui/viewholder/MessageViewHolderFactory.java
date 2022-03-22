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
//    public static MessageViewHolder createOpenChannelViewHolder(@NonNull LayoutInflater inflater,
//                                                                @NonNull ViewGroup parent,
//                                                                MessageType viewType,
//                                                                boolean useMessageGroupUI) {
//        MessageViewHolder holder;
//        switch (viewType) {
//            case VIEW_TYPE_USER_MESSAGE_ME:
//            case VIEW_TYPE_USER_MESSAGE_OTHER:
//                holder = new OpenChannelUserMessageViewHolder(DataBindingUtil.inflate(inflater, R.layout.sb_view_open_channel_user_message, parent, false), useMessageGroupUI);
//                break;
//            case VIEW_TYPE_FILE_MESSAGE_ME:
//            case VIEW_TYPE_FILE_MESSAGE_OTHER:
//                holder = new OpenChannelFileMessageViewHolder(DataBindingUtil.inflate(inflater, R.layout.sb_view_open_channel_file_message, parent, false), useMessageGroupUI);
//                break;
//            case VIEW_TYPE_FILE_MESSAGE_IMAGE_ME:
//            case VIEW_TYPE_FILE_MESSAGE_IMAGE_OTHER:
//                holder = new OpenChannelImageFileMessageViewHolder(DataBindingUtil.inflate(inflater, R.layout.sb_view_open_channel_file_image_message, parent, false), useMessageGroupUI);
//                break;
//            case VIEW_TYPE_FILE_MESSAGE_VIDEO_ME:
//            case VIEW_TYPE_FILE_MESSAGE_VIDEO_OTHER:
//                holder = new OpenChannelVideoFileMessageViewHolder(DataBindingUtil.inflate(inflater, R.layout.sb_view_open_channel_file_video_message, parent, false), useMessageGroupUI);
//                break;
//            case VIEW_TYPE_TIME_LINE:
//                holder = new TimelineViewHolder(DataBindingUtil.inflate(inflater, R.layout.sb_view_time_line_message, parent, false), useMessageGroupUI);
//                break;
//            case VIEW_TYPE_ADMIN_MESSAGE:
//                holder = new OpenChannelAdminMessageViewHolder(DataBindingUtil.inflate(inflater, R.layout.sb_view_open_channel_admin_message, parent, false), useMessageGroupUI);
//                break;
//            default:
//                // unknown message type
//                holder = new OpenChannelUserMessageViewHolder(DataBindingUtil.inflate(inflater, R.layout.sb_view_open_channel_user_message, parent, false), useMessageGroupUI);
//        }
//        return holder;
//    }

    public static MessageViewHolder createViewHolder(@NonNull LayoutInflater inflater,
                                                     @NonNull ViewGroup parent,
                                                     MessageType viewType) {
        MessageViewHolder holder;
        switch (viewType) {
            case VIEW_TYPE_USER_MESSAGE_ME:
//                holder = new MyUserMessageViewHolder(DataBindingUtil.inflate(inflater, R.layout.sb_view_my_user_message, parent, false));
//                break;
            case VIEW_TYPE_USER_MESSAGE_OTHER:
                holder = new OtherUserMessageViewHolder(DataBindingUtil.inflate(inflater, R.layout.sb_view_other_user_message, parent, false));
                break;
            case VIEW_TYPE_FILE_MESSAGE_ME:
                holder = new MyFileMessageViewHolder(DataBindingUtil.inflate(inflater, R.layout.sb_view_my_file_message, parent, false));
                break;
            case VIEW_TYPE_FILE_MESSAGE_OTHER:
                holder = new OtherFileMessageViewHolder(DataBindingUtil.inflate(inflater, R.layout.sb_view_other_file_message, parent, false));
                break;
            case VIEW_TYPE_FILE_MESSAGE_IMAGE_ME:
                holder = new MyImageMessageViewHolder(DataBindingUtil.inflate(inflater, R.layout.sb_view_my_file_image_message, parent, false));
                break;
            case VIEW_TYPE_FILE_MESSAGE_IMAGE_OTHER:
                holder = new OtherImageMessageViewHolder(DataBindingUtil.inflate(inflater, R.layout.sb_view_other_file_image_message, parent, false));
                break;

            case VIEW_TYPE_POLL_SUMMARY:
                holder = new PollSummaryMessageViewHolder(DataBindingUtil.inflate(inflater, R.layout.sb_view_poll_summary_message, parent, false));
                break;
//            case VIEW_TYPE_FILE_MESSAGE_VIDEO_ME:
//                holder = new MyVideoFileMessageViewHolder(DataBindingUtil.inflate(inflater, R.layout.sb_view_my_file_video_message, parent, false), useMessageGroupUI);
//                break;
//            case VIEW_TYPE_FILE_MESSAGE_VIDEO_OTHER:
//                holder = new OtherVideoFileMessageViewHolder(DataBindingUtil.inflate(inflater, R.layout.sb_view_other_file_video_message, parent, false), useMessageGroupUI);
//                break;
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
        MessageType type = MessageType.VIEW_TYPE_USER_MESSAGE_OTHER;


        switch (MessageType.from(message.getType())) {
            case VIEW_TYPE_USER_MESSAGE_ME:
            case VIEW_TYPE_USER_MESSAGE_OTHER:
                type = MessageType.VIEW_TYPE_USER_MESSAGE_OTHER;
                break;

            case VIEW_TYPE_FILE_MESSAGE_ME:
            case VIEW_TYPE_FILE_MESSAGE_OTHER:
                type = MessageType.VIEW_TYPE_FILE_MESSAGE_OTHER;
                break;
            case VIEW_TYPE_FILE_MESSAGE_IMAGE_ME:
            case VIEW_TYPE_FILE_MESSAGE_IMAGE_OTHER:
                type = MessageType.VIEW_TYPE_FILE_MESSAGE_IMAGE_OTHER;
                break;
            case VIEW_TYPE_POLL_SUMMARY:
                type = MessageType.VIEW_TYPE_POLL_SUMMARY;
                break;
            case VIEW_TYPE_FILE_MESSAGE_VIDEO_ME:
                break;
            case VIEW_TYPE_FILE_MESSAGE_VIDEO_OTHER:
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
                throw new IllegalStateException("Unexpected value: " + message.getType());
        }

//        if (message instanceof UserChatMessage) {
//            if (MessageUtils.isMine(message)) {
//                type = MessageType.VIEW_TYPE_USER_MESSAGE_ME;
//            } else {
//            }
//        } else if (message instanceof FileMessage) {
//            FileMessage fileMessage = (FileMessage) message;
//            String mimeType = fileMessage.getType().toLowerCase();
//            if (mimeType.startsWith(StringSet.image)) {
//                if (mimeType.contains(StringSet.svg)) {
//                    if (MessageUtils.isMine(message)) {
//                        type = MessageType.VIEW_TYPE_FILE_MESSAGE_ME;
//                    } else {
//                        type = MessageType.VIEW_TYPE_FILE_MESSAGE_OTHER;
//                    }
//                } else {
//                    // If the sender is current user
//                    if (MessageUtils.isMine(message)) {
//                        type = MessageType.VIEW_TYPE_FILE_MESSAGE_IMAGE_ME;
//                    } else {
//                        type = MessageType.VIEW_TYPE_FILE_MESSAGE_IMAGE_OTHER;
//                    }
//                }
//            } else if (mimeType.startsWith(StringSet.video)) {
//                if (MessageUtils.isMine(message)) {
//                    type = MessageType.VIEW_TYPE_FILE_MESSAGE_VIDEO_ME;
//                } else {
//                    type = MessageType.VIEW_TYPE_FILE_MESSAGE_VIDEO_OTHER;
//                }
//            } else {
//                if (MessageUtils.isMine(message)) {
//                    type = MessageType.VIEW_TYPE_FILE_MESSAGE_ME;
//                } else {
//                    type = MessageType.VIEW_TYPE_FILE_MESSAGE_OTHER;
//                }
//            }
//        } else if (message instanceof TimelineMessage) {
//            type = MessageType.VIEW_TYPE_TIME_LINE;
//        } else if (message instanceof AdminMessage) {
//            type = MessageType.VIEW_TYPE_ADMIN_MESSAGE;
//        } else {
//            if (MessageUtils.isMine(message)) {
//                type = MessageType.VIEW_TYPE_UNKNOWN_MESSAGE_ME;
//            } else {
//                type = MessageType.VIEW_TYPE_UNKNOWN_MESSAGE_OTHER;
//            }
//        }

        return type;
    }
}
