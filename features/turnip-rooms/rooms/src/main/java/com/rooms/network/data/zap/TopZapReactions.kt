package com.rooms.network.data.zap

import androidx.annotation.Keep

@Keep
class TopZapReactions {
    var _id: String? = null
    var userId: String? = null
    var profilePic: String? = null
    var reactionId: String? = null
    var updatedAt: String? = null
    var username: String? = null
    var reactionUrl: String? = null

    constructor(id : String,url : String) {
        _id = id
        reactionUrl = url
    }
}