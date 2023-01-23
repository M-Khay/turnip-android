package com.rooms.network.data.zap.reaction

import androidx.annotation.Keep
import com.rooms.database.zapReaction.ZapReactionItem

@Keep
data class CustomZapReactionsResponse(val data : CustomZapReactions)

@Keep
data class CustomZapReactions(val reactions : List<CustomReactionData>)

@Keep
data class CustomReactionData(val id : String, val name : String,val tag : String, val thumbnailUrl : String, val score : Int, val url : String) {

    fun toZapReactionItem() : ZapReactionItem {
        return ZapReactionItem(id,name,tag,thumbnailUrl,score,url,"",false)
    }
 }