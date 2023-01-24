package com.rooms.util

import android.content.Context
import com.example.turnip_media_creator.view.AssetUtil.getAllReactsDownloaded
import com.rooms.database.zapReaction.ZapReactionItem
import com.rooms.network.data.zap.ZapReactionInfo

object ZapReactionUtil {

    fun getZapReactionsMap(list : List<ZapReactionItem>, context: Context) : HashMap<String,ZapReactionInfo> {
        val reactions = getAllReactsDownloaded(context)
        val reactionMap : HashMap<String,ZapReactionInfo> = hashMapOf()
        list.forEach { item ->
            reactions!!.firstOrNull { it.name.equals(item.id) }?.let { filePath ->
                reactionMap[item.id] = ZapReactionInfo(item.id,item.thumbnailUrl,filePath.inputStream())
            }
        }
        return reactionMap
    }

    fun getZapReactionsList(list : List<ZapReactionItem>, context: Context) : List<ZapReactionInfo> {
        val reactions = getAllReactsDownloaded(context)
        val reactionList : MutableList<ZapReactionInfo> = mutableListOf()
        list.forEach { item ->
            reactions?.firstOrNull { it.name.contains(item.tag) }?.let { filePath ->
                reactionList.add(ZapReactionInfo(item.id,item.thumbnailUrl,filePath.inputStream()))
            }
        }
        return reactionList
    }
}