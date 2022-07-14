package com.rooms.ui.club.zap.adapter
//
//enum class ZapType {
//    ORIGINAL("original",0),
//    ZAPBACK("zapBack",1)
//
//    val type:String
//    val value: Int
//}

enum class ZapType(var type: String, var value: Int) {
    UNKNOWN("unknown", 0),
    ORIGINAL("original", 1),
    ZAPBACK("zapBack", 2);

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
