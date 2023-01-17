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

    fun trackOpenFriendsFeed() {
        val eventName = Analytics.TRACK_ZAP_OPEN_FRIENDS_FEED
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    fun trackOpenExploreFeed() {
        val eventName = Analytics.TRACK_ZAP_OPEN_EXPLORE_FEED
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }


    fun trackOpenProfileFeed() {
        val eventName = Analytics.TRACK_ZAP_OPEN_PROFILE_FEED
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

    fun trackPostNewZap(zapID: String, zapType: String, parentZapId: String?) {
        firebaseTrackerProperties.add(Property("zap_id", zapID))
        firebaseTrackerProperties.add(Property("zap_type", zapType))
        firebaseTrackerProperties.add(Property("parent_zap_id", parentZapId ?: ""))
        mixPanelTrackerProperties.put("zap_id", zapID)
        mixPanelTrackerProperties.put("feed_type", zapType)
        mixPanelTrackerProperties.put("parent_zap_id", parentZapId ?: "")
        val eventName = Analytics.TRACK_POST_NEW_ZAP
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }


    fun trackClickZap(zapDetails: ZapDetails, feedType: String, currentPosition: Int) {
        val eventName = Analytics.CLICK_ZAP
        addFirebaseTrackerProperties(feedType, currentPosition, zapDetails)
        addMixPanelTrackerProperties(feedType, currentPosition, zapDetails)
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    fun trackViewZap(zap: ZapDetails, time: Long, feedType: String,currentPosition: Int) {
        val eventName = Analytics.TRACK_ZAP_VIEW
        addFirebaseTrackerProperties(feedType, currentPosition, zap)
        addMixPanelTrackerProperties(feedType, currentPosition, zap)
        addDurationToProperties(time)
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    private fun addDurationToProperties(time: Long) {
        mixPanelTrackerProperties.put("duration",time)
        firebaseTrackerProperties.add(Property("duration",time.toString()))
    }


    fun trackClickAddZapReaction(
        zapDetails: ZapDetails, feedType: String, currentPosition: Int
    ) {
        addFirebaseTrackerProperties(feedType, currentPosition, zapDetails)
        addMixPanelTrackerProperties(feedType, currentPosition, zapDetails)
        val eventName = Analytics.ZAP_CLICK_ADD_REACTION
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    // currently we are not sending any additional properties with click_add_reaction event
    // in future replace it with the function above.
    fun trackClickAddZapReaction(
    ) {
        val eventName = Analytics.ZAP_CLICK_ADD_REACTION
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }


    fun trackClickViewZapReaction(
        zapDetails: ZapDetails, feedType: String, currentPosition: Int
    ) {
        addFirebaseTrackerProperties(feedType, currentPosition, zapDetails)
        addMixPanelTrackerProperties(feedType, currentPosition, zapDetails)
        val eventName = Analytics.ZAP_CLICK_VIEW_REACTION
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)


    }

    fun trackAddZapReaction(
        zapDetails: ZapDetails, feedType: String, currentPosition: Int, reactionKey: String
    ) {
        addFirebaseTrackerProperties(feedType, currentPosition, zapDetails)
        mixPanelTrackerProperties.put("reaction_typ", reactionKey)
        addMixPanelTrackerProperties(feedType, currentPosition, zapDetails)
        firebaseTrackerProperties.add(Property("reaction_typ", reactionKey))
        val eventName = Analytics.ZAP_ADD_REACTION
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)

    }

    fun trackAddZapBack(
        zapDetails: ZapDetails, feedType: String, currentPosition: Int
    ) {
        addFirebaseTrackerProperties(feedType, currentPosition, zapDetails)
        addMixPanelTrackerProperties(feedType, currentPosition, zapDetails)
        val eventName = Analytics.ZAP_ADD_ZAPBACK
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

    private fun addFirebaseTrackerProperties(
        feedType: String,
        currentPosition: Int?,
        zapDetails: ZapDetails
    ) {
        firebaseTrackerProperties.add(Property("zap_id", zapDetails._id))
        firebaseTrackerProperties.add(Property("feed_type", feedType))
        firebaseTrackerProperties.add(Property("feed_rank", currentPosition?.toString() ?: ""))
        if (zapDetails is ZapBackDetails) {
            firebaseTrackerProperties.add(Property("chain_position", (zapDetails.parents.size + 1).toString()))
            firebaseTrackerProperties.add(Property("chain_length", "0"))
        }
        firebaseTrackerProperties.add(Property("current_reaction_count", zapDetails.reactions?.count?.toString() ?: ""))
        firebaseTrackerProperties.add(Property("current_zapback_count", zapDetails.zapBackCount?.toString() ?: ""))


    }

    private fun addMixPanelTrackerProperties(
        feedType: String,
        currentPosition: Int?,
        zapDetails: ZapDetails
    ) {
        mixPanelTrackerProperties.put("zap_id", zapDetails._id)
        mixPanelTrackerProperties.put("feed_type", feedType)
        mixPanelTrackerProperties.put("feed_rank", currentPosition?.toString())
        mixPanelTrackerProperties.put("current_zapback_count", zapDetails.zapBackCount)
        if (zapDetails is ZapBackDetails) {
            mixPanelTrackerProperties.put("chain_length", (zapDetails.parents + 1).toString())
            mixPanelTrackerProperties.put("chain_position", "0")
        }
        mixPanelTrackerProperties.put("current_reaction_count", zapDetails.reactions?.count)
        mixPanelTrackerProperties.put("current_zapback_count", zapDetails.zapBackCount)
    }
}