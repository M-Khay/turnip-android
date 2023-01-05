package com.rooms.network.data.zap

import androidx.annotation.Keep
import com.rooms.network.data.zap.TopZapReactions
import com.rooms.database.zapReaction.ZapReactionItem
import com.rooms.network.data.zap.ZapReactions.UserZapReaction

@Keep
class ZapReactions {
    var count = 0
    var topReactions: List<TopZapReactions>? = null
    var allReactions: List<ZapReactionInfo>? = null
    var userReaction: UserZapReaction? = null

    @Keep
    inner class UserZapReaction {
        var _id: String? = null
        var userId: String? = null
        var profilePic: String? = null
        var reactionId: String? = null
        var reactionUrl: String? = null
        var updatedAt: String? = null
        var username: String? = null
    }
}