package com.rooms.ui.zap

import android.content.Context
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.network.data.roomdetails.RoomType
import com.rooms.network.data.zap.ZapBackDetails
import com.rooms.network.data.zap.ZapDetails
import com.rooms.util.Analytics
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.auth.util.AuthPrefsUtil
import org.json.JSONObject
import kotlin.math.roundToInt

class ZapEventTrackerHelper(context: Context?) {
    private val mContext: Context?
    val firebaseTrackerProperties = mutableListOf<Property>()
    val mixPanelTrackerProperties = JSONObject()

    init {
        mContext = context
        firebaseTrackerProperties.add(Property("profile", AuthPrefsUtil.getPrimaryClubId()))
        firebaseTrackerProperties.add(Property("user", AuthPrefsUtil.getUserId()))
        mixPanelTrackerProperties.put("profile", AuthPrefsUtil.getPrimaryClubId())
        mixPanelTrackerProperties.put("user", AuthPrefsUtil.getUserId())
    }

    fun trackOpenFriendsFeed(time: Long?) {
        val eventName = Analytics.TRACK_ZAP_OPEN_FRIENDS_FEED
        addTimeElapsedProperty(time)
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    fun trackOpenExploreFeed(time: Long?) {
        val eventName = Analytics.TRACK_ZAP_OPEN_EXPLORE_FEED
        addTimeElapsedProperty(time)
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }


    fun trackOpenProfileFeed(time: Long?, profileId : String) {
        val eventName = Analytics.TRACK_ZAP_OPEN_PROFILE_FEED
        addTimeElapsedProperty(time)
        addPropertyValues("whoseProfile",profileId)
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    private fun addPropertyValues(property: String, value: String) {
        mixPanelTrackerProperties.put(property,value)
        firebaseTrackerProperties.add(Property(property,value))    }

    fun trackOpenNotifications(time: Long?) {
        val eventName = Analytics.TRACK_ZAP_OPEN_NOTIFICATIONS
        addTimeElapsedProperty(time)
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    fun trackCreateNewZap() {
        val eventName = Analytics.TRACK_CREATE_NEW_ZAP
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }


    fun trackPostNewZap(zapID: String, time: Long?) {
        addPropertyValues("zap_id",zapID)
        addTimeElapsedProperty(time)
        val eventName = Analytics.TRACK_POST_NEW_ZAP
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }


    fun trackClickZap(zapDetails: ZapDetails, feedType: String, currentPosition: Int) {
        val eventName = Analytics.CLICK_ZAP
        addZapDetailsToProperties(feedType, currentPosition, zapDetails)
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    fun trackViewZap(
        zap: ZapDetails,
        time: Long?,
        feedType: String,
        currentPosition: Int,
        xPosition : Int,
        chainLength: Int
    ) {
        val eventName = Analytics.TRACK_ZAP_VIEW
        addZapDetailsToProperties(feedType, currentPosition, zap)
        addChainPositionToProperties(xPosition,chainLength)
        addTimeElapsedProperty(time)
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    fun trackViewZapDetails(zap: String, time: Long?) {
        val eventName = Analytics.TRACK_ZAP_DETAIL
        addPropertyValues("zap_id",zap)
        addTimeElapsedProperty(time)
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    fun trackViewSearchPage( time: Long?) {
        val eventName = Analytics.TRACK_VIEW_SEARCH_PAGE
        addTimeElapsedProperty(time)
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    private fun addTimeElapsedProperty(time: Long?) {
        time?.let {
            addPropertyValues("duration", ((System.currentTimeMillis() - it).toDouble() / 1000).roundToInt().toString())
        }
    }

    fun trackClickAddZapReaction(
        zapDetails: ZapDetails, feedType: String, currentPosition: Int,xPosition: Int, chainLength : Int
    ) {
        addZapDetailsToProperties(feedType, currentPosition, zapDetails)
        addChainPositionToProperties(xPosition,chainLength)
        val eventName = Analytics.ZAP_CLICK_ADD_REACTION
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    fun trackClickCreateZap(pageType : String
    ) {
        val eventName = Analytics.TRACK_CLICK_CREATE_ZAP
        addPropertyValues("page_type",pageType)
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    fun trackClickViewZapReaction(
        zapDetails: ZapDetails, feedType: String, currentPosition: Int, xPosition: Int,chainLength : Int
    ) {
        addZapDetailsToProperties(feedType, currentPosition, zapDetails)
        addChainPositionToProperties(xPosition,chainLength)
        val eventName = Analytics.ZAP_CLICK_VIEW_REACTION
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }


    fun trackViewClubPage(time: Long?) {
        val eventName = Analytics.TRACK_VIEW_CLUBS_PAGE
        addTimeElapsedProperty(time)
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    fun trackAddZapReaction(
        zapDetails: ZapDetails, feedType: String, currentPosition: Int,
        reactionKey: String,  xPosition: Int, chainLength : Int
    ) {
        addZapDetailsToProperties(feedType, currentPosition, zapDetails)
        addChainPositionToProperties(xPosition,chainLength)
        addPropertyValues("reaction_typ",reactionKey)
        val eventName = Analytics.ZAP_ADD_REACTION
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    fun trackAddZapBack(
        zapDetails: ZapDetails, feedType: String, currentPosition: Int, xPosition: Int,chainLength : Int
    ) {
        addZapDetailsToProperties(feedType, currentPosition, zapDetails)
        addChainPositionToProperties(xPosition,chainLength)
        val eventName = Analytics.ZAP_ADD_ZAPBACK
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    fun trackClickPostZap(parentZapId: String, second: Long?) {
        val eventName = Analytics.TRACK_CLICK_POST_ZAP
        addPropertyValues("parent_zap_id",parentZapId)
        addTimeElapsedProperty(second)
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    fun trackClickRetryPostZap(parentZapId: String) {
        val eventName = Analytics.TRACK_CLICK_RETRY_POST_ZAP
        addPropertyValues("parent_zap_id",parentZapId)
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }


    fun trackSendChatEvent(roomInfo: RoomInfo?, textSent: String) {
        var eventName = Analytics.TA_SEND_TEXT_CHAT_CHATROOM
        if (roomInfo?.roomType == RoomType.AUDIO.value) {
            eventName = Analytics.TA_SEND_TEXT_CHAT_AUDIOROOM
        }
        roomInfo?.let {
            val properties = listOf(
                Property("club_id", it.club?._id ?: ""),
                Property("room_id", it._id),
                Property("char_count", textSent.length.toString()),
                Property("user_role", roomInfo.role)

            )
            mContext?.let {
                AnalyticsApiImpl.trackOnFirebase(mContext, eventName, properties)
            }
        }
    }

    private fun addZapDetailsToProperties(
        feedType: String,
        currentPosition: Int?,
        zapDetails: ZapDetails
    ) {
        addPropertyValues("zap_id",zapDetails._id)
        addPropertyValues("format","image")
        addPropertyValues("page_type", feedType)
        addPropertyValues("feed_rank", ((currentPosition ?: 0) +1).toString())
        addPropertyValues("reaction_count", zapDetails.reactions?.count?.toString() ?: "")
        addPropertyValues("zapback_count", zapDetails.zapBackCount?.toString() ?: "")
        addPropertyValues("name",zapDetails.userUsername)
    }

    private fun addChainPositionToProperties(xPosition: Int, chainLength: Int) {
        addPropertyValues("chain_position", (xPosition.plus(1)).toString())
        addPropertyValues("chain_length", chainLength.toString())
    }

}