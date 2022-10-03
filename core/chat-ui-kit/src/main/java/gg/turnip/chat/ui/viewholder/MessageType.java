package gg.turnip.chat.ui.viewholder;

/**
 * Represents type of messages.
 */
public enum MessageType {
    VIEW_TYPE_USER_MESSAGE_ME("chat", 0),
    VIEW_TYPE_USER_MESSAGE_OTHER("chat", 1),
    VIEW_TYPE_FILE_MESSAGE_ME("file", 2),
    VIEW_TYPE_FILE_MESSAGE_OTHER("file", 3),
    VIEW_TYPE_FILE_MESSAGE_IMAGE_ME("image", 4),
    VIEW_TYPE_FILE_MESSAGE_IMAGE_OTHER("image", 5),
    VIEW_TYPE_FILE_MESSAGE_VIDEO_ME("video", 6),
    VIEW_TYPE_FILE_MESSAGE_VIDEO_OTHER("video", 7),
    VIEW_TYPE_ADMIN_MESSAGE("admin", 8),
    VIEW_TYPE_TIME_LINE("time_line", 9),
    VIEW_TYPE_UNKNOWN_MESSAGE_ME("unknown", 10),
    VIEW_TYPE_UNKNOWN_MESSAGE_OTHER("unknown", 11),
    VIEW_TYPE_POLL_SUMMARY("pollSummary", 12),
    VIEW_TYPE_USER_MESSAGE_OTHER_WITH_REPLY("chat", 13),
    VIEW_TYPE_FILE_MESSAGE_OTHER_WITH_REPLY("file", 14),
    VIEW_TYPE_FILE_MESSAGE_IMAGE_OTHER_WITH_REPLY("image", 15),
    VIEW_TYPE_FILE_MESSAGE_VIDEO_OTHER_WITH_REPLY("video", 17);

    String type;
    int value;

    MessageType(String type, int value) {
        this.type = type;
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public static MessageType from(String type) {
        //  TODO
        //  remove this type == null hack, this is only
        //  because in older version of our app when sending messages we were not sending type, and hence it was coming out to be null.
        if(type == null){
            return VIEW_TYPE_USER_MESSAGE_OTHER;
        }
        for (MessageType t : values()) {
            if (type != null)
                if (t.type.equalsIgnoreCase(type)) {
                    return t;
                }
        }
        return VIEW_TYPE_UNKNOWN_MESSAGE_OTHER;
    }


    public static MessageType from(int value) {
        for (MessageType type : values()) {
            if (type.value == value) {
                return type;
            }
        }
        return VIEW_TYPE_UNKNOWN_MESSAGE_OTHER;
    }

}
