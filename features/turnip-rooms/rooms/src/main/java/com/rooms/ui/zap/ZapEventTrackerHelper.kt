package com.rooms.ui.zap

import android.content.Context
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.network.data.roomdetails.RoomType
import com.rooms.network.data.zap.ZapDetails
import com.rooms.util.Analytics
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.auth.util.Prefs
import gg.turnip.streamer.utils.Constants.FEATURE_ZAPS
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

    private fun addPropertyValues(property: String, value: String) {
        mixPanelTrackerProperties.put(property,value)
        firebaseTrackerProperties.add(Property(property,value))    }

    fun trackCreateNewZap(feedType: String) {
        val eventName = Analytics.TRACK_CREATE_NEW_ZAP
        addPropertyValues("page_type", feedType)
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }


    fun trackPostNewZap(zapID: String, time: Long?, parentZapId: String?) {
        addPropertyValues("zap_id",zapID)
        time?.let {
            addPropertyValues("upload_duration",((System.currentTimeMillis() - it).toDouble() / 1000).roundToInt().toString())
        }
        parentZapId?.let {
            addPropertyValues("parent_zap_id",it)
        }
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

    fun trackAddZapReaction(
        zapDetails: ZapDetails, feedType: String, currentPosition: Int,
        reactionKey: String,  xPosition: Int, chainLength : Int
    ) {
        addZapDetailsToProperties(feedType, currentPosition, zapDetails)
        addChainPositionToProperties(xPosition,chainLength)
        addPropertyValues("reaction_type",reactionKey)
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

    fun trackClickPostZap(second: Long?) {
        val eventName = Analytics.TRACK_CLICK_POST_ZAP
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
    }

    private fun addChainPositionToProperties(xPosition: Int, chainLength: Int) {
        addPropertyValues("chain_position", (xPosition.plus(1)).toString())
        addPropertyValues("chain_length", chainLength.toString())
    }

    fun trackPageViewEvent(pageType: String) {
        if (isZapsEnabled()) {
            val eventName = Analytics.TRACK_PAGE_VIEW
            addPropertyValues("page_type",pageType)
            mContext?.let {
                AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
            }
            AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
        }
    }

    fun trackPageViewDuration(eventName: String,startTime: Long?, zap_id : String?,whose_profile : String?) {
        if (isZapsEnabled()) {
        addTimeElapsedProperty(startTime)
        zap_id?.let {
            addPropertyValues("zap_id",it)
        }
        whose_profile?.let {
            addPropertyValues("whose_profile",it)
        }
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
        }
    }

    var isZapsEnabled : Boolean? = null

    fun isZapsEnabled() : Boolean {
        return if (isZapsEnabled != null) {
             isZapsEnabled!!
        } else if (AuthPrefsUtil.isUserTokenPresent()) {
            isZapsEnabled = Prefs.getBoolean(FEATURE_ZAPS)
            isZapsEnabled!!
        } else {
            false
        }
    }

}