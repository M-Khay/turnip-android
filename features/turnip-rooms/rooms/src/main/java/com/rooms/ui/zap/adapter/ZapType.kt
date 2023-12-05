package com.rooms.ui.zap.adapter

enum class ZapType(var type: String, var value: Int) {
    UNKNOWN("unknown", 0),
    ORIGINAL("original", 1),
    ZAPBACK("zapBack", 2),
    GRAND_PARENT("grand_parent", 3),
    HEADER("header",4),
    SUGGESTED_PROFILE("suggested_profile",5),
    EXPLORE_REDIRECT("explore_redirect",6),
    USER_INTEREST_WIDGET("interest_widget",7),
    FRIENDS_FEED_FOOTER("friends_feed_footer",8),
    EXPLORE_FEED_HEADER("explore_feed_header",9),
    LOADING_MORE_ZAPS("loading_more_zaps",10),
    BANNER("banner",11),
    CAROUSEL("carousel",12);



    companion object {
        fun from(type: String?): ZapType {

            for (t in ZapType.values()) {
                if (type != null) if (t.type.equals(type, ignoreCase = true)) {
                    return t
                }
            }
            return UNKNOWN
        }

        fun from(value: Int): ZapType {
            for (type in ZapType.values()) {
                if (type.value == value) {
                    return type
                }
            }
            return UNKNOWN
        }
    }
}
