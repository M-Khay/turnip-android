package com.rooms.ui.zap

import android.content.Context
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.network.data.roomdetails.RoomType
import com.rooms.util.Analytics
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.auth.util.AuthPrefsUtil

class ZapEventTrackerHelper(context: Context) {
    private val mContext: Context
    val properties = mutableListOf<Property>()

    init{
        mContext= context
        properties.add(Property("profile", AuthPrefsUtil.getProfileId()))
        properties.add(Property("user", AuthPrefsUtil.getUserId()))
    }

    fun trackOpenFriendsFeed(){
        var eventName = Analytics.TRACK_ZAP_OPEN_FRIENDS_FEED
        AnalyticsApiImpl.trackOnFirebase(mContext, eventName,properties)
    }

    fun trackOpenExploreFeed(){
        var eventName = Analytics.TRACK_ZAP_OPEN_EXPLORE_FEED
        AnalyticsApiImpl.trackOnFirebase(mContext, eventName,properties)

    }


    fun trackCreateNewZap(){
        var eventName = Analytics.TRACK_CREATE_NEW_ZAP
        AnalyticsApiImpl.trackOnFirebase(mContext, eventName,properties)
    }

    fun trackPostNewZap(zapID:String,zapType:String,parentZapId:String){
        properties.add(Property("zap_id", zapID))
        properties.add(Property("zap_type", zapType))
        properties.add(Property("parent_zap_id",parentZapId))
        var eventName = Analytics.TRACK_POST_NEW_ZAP
        AnalyticsApiImpl.trackOnFirebase(mContext, eventName,properties)
    }


    fun trackClickZap(zapID:String,feedType:String,currentPosition:Int,chainLength:Int,chainPosition:Int,reactionCount:Int,zapBackCount:Int){
        properties.add(Property("zap_id", zapID))
        properties.add(Property("feed_type", feedType))
        properties.add(Property("feed_rank",currentPosition.toString()))
        properties.add(Property("chain_position",chainPosition.toString()))
        properties.add(Property("chain_length",chainLength.toString()))
        properties.add(Property("current_reaction_count",reactionCount.toString()))
        properties.add(Property("current_zapback_count",zapBackCount.toString()))
        var eventName = Analytics.CLICK_ZAP
        AnalyticsApiImpl.trackOnFirebase(mContext, eventName,properties)
    }


    fun trackClickAddZapReaction(zapID:String,feedType:String,currentPosition:Int,chainLength:Int,chainPosition:Int,reactionCount:Int,zapBackCount:Int){
        properties.add(Property("zap_id", zapID))
        properties.add(Property("feed_type", feedType))
        properties.add(Property("feed_rank",currentPosition.toString()))
        properties.add(Property("chain_position",chainPosition.toString()))
        properties.add(Property("chain_length",chainLength.toString()))
        properties.add(Property("current_reaction_count",reactionCount.toString()))
        properties.add(Property("current_zapback_count",zapBackCount.toString()))
        var eventName = Analytics.ZAP_CLICK_ADD_REACTION
        AnalyticsApiImpl.trackOnFirebase(mContext, eventName,properties)
    }



    fun trackClickViewZapReaction(zapID:String,feedType:String,currentPosition:Int,chainLength:Int,chainPosition:Int,reactionCount:Int,zapBackCount:Int){
        properties.add(Property("zap_id", zapID))
        properties.add(Property("feed_type", feedType))
        properties.add(Property("feed_rank",currentPosition.toString()))
        properties.add(Property("chain_position",chainPosition.toString()))
        properties.add(Property("chain_length",chainLength.toString()))
        properties.add(Property("current_reaction_count",reactionCount.toString()))
        properties.add(Property("current_zapback_count",zapBackCount.toString()))
        var eventName = Analytics.ZAP_CLICK_VIEW_REACTION
        AnalyticsApiImpl.trackOnFirebase(mContext, eventName,properties)
    }

    fun trackAddZapReaction(zapID:String,feedType:String,currentPosition:Int,chainLength:Int,chainPosition:Int,reactionCount:Int,zapBackCount:Int, reactionId:String){
        properties.add(Property("zap_id", zapID))
        properties.add(Property("feed_type", feedType))
        properties.add(Property("feed_rank",currentPosition.toString()))
        properties.add(Property("chain_position",chainPosition.toString()))
        properties.add(Property("chain_length",chainLength.toString()))
        properties.add(Property("current_reaction_count",reactionCount.toString()))
        properties.add(Property("current_zapback_count",zapBackCount.toString()))
        properties.add(Property("reaction_type",reactionId))
        var eventName = Analytics.ZAP_ADD_REACTION
        AnalyticsApiImpl.trackOnFirebase(mContext, eventName,properties)
    }

    fun trackAddZapBack(zapID:String,feedType:String,currentPosition:Int,chainLength:Int,chainPosition:Int,reactionCount:Int,zapBackCount:Int){
        properties.add(Property("zap_id", zapID))
        properties.add(Property("feed_type", feedType))
        properties.add(Property("feed_rank",currentPosition.toString()))
        properties.add(Property("chain_position",chainPosition.toString()))
        properties.add(Property("chain_length",chainLength.toString()))
        properties.add(Property("current_reaction_count",reactionCount.toString()))
        properties.add(Property("current_zapback_count",zapBackCount.toString()))
        var eventName = Analytics.ZAP_ADD_ZAPBACK
        AnalyticsApiImpl.trackOnFirebase(mContext, eventName,properties)
    }


    fun trackSendChatEvent(roomInfo: RoomInfo?, textSent: String) {
        var eventName = Analytics.TA_SEND_TEXT_CHAT_CHATROOM
        if (roomInfo?.roomType == RoomType.AUDIO.value) {
            eventName = Analytics.TA_SEND_TEXT_CHAT_AUDIOROOM
        }
        roomInfo?.let {
            val properties = listOf<Property>(
                Property("club_id", it.club?._id ?: ""),
                Property("room_id", it._id),
                Property("char_count", textSent.length.toString()),
                Property("user_role", roomInfo?.role ?: "")

            )
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, properties)
        }

    }

}