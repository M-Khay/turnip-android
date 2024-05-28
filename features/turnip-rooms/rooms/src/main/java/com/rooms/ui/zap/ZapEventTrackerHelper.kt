package com.rooms.ui.zap

import android.content.Context
import android.util.Log
import com.appsflyer.AppsFlyerLib
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.network.data.roomdetails.RoomType
import com.rooms.network.data.zap.CTADetails
import com.rooms.network.data.zap.ZapDetails
import com.rooms.network.data.zap.ZapFeedChainItem
import com.rooms.ui.navcontainer.ZapContainerFragment
import com.rooms.ui.zap.adapter.ZapType
import com.rooms.util.Analytics
import com.rooms.util.Analytics.VIEW_CACHED_EXPLORE_FEED
import com.rooms.util.Analytics.VIEW_CACHED_FRIENDS_FEED
import com.rooms.util.USER_INTEREST_WIDGET_CLICK_COUNT
import com.rooms.util.USER_INTEREST_WIDGET_IMPRESSION_COUNT
import com.turnipstyle.util.RandomUtils.getUniqueDeviceId
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.auth.network.data.UserInterestObject
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.auth.util.AuthPrefsUtil.getSubscriptionTier
import gg.turnip.auth.util.Constants.FEATURE_ZAPS
import gg.turnip.auth.util.Prefs
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

class ZapEventTrackerHelper(context: Context?) {
    private val mContext: Context?
    val firebaseTrackerProperties = mutableListOf<Property>()
    val mixPanelTrackerProperties = JSONObject()

    companion object {
        val TAG = ZapEventTrackerHelper.javaClass.name
    }

    init {
        mContext = context
        firebaseTrackerProperties.add(Property("profile", AuthPrefsUtil.getPrimaryClubId()))
        firebaseTrackerProperties.add(Property("user", AuthPrefsUtil.getUserId()))
        mixPanelTrackerProperties.put("profile_id", AuthPrefsUtil.getPrimaryClubId())
        mixPanelTrackerProperties.put("user_id", AuthPrefsUtil.getUserId())
        mixPanelTrackerProperties.put("subscription_status", if (AuthPrefsUtil.isPrimaryClubAiSubscribed()) "pro" else "free" )
        mixPanelTrackerProperties.put("subscription_tier", getSubscriptionTier() )
    }

    private fun addPropertyValues(property: String, value: String?) {
        mixPanelTrackerProperties.put(property, value)
        value?.let {
            firebaseTrackerProperties.add(Property(property, it))
        }
    }

    private fun addPropertyValueLists(property: String, value: JsonArray) {
        mixPanelTrackerProperties.put(property, value)
        firebaseTrackerProperties.add(Property(property, value.toString()))
    }

    fun trackCreateNewZap(feedType: String) {
        val eventName = Analytics.TRACK_CREATE_NEW_ZAP
        addPropertyValues("page_type", feedType)
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }


    fun trackPostNewZap(
        zapID: String,
        time: Long?,
        parentZapId: String?,
        coverId: String?,
        coverType: String?,
        attributes: String?,
        sourceCtaSubType: String?,
        analytics: JsonObject?
    ) {
        addPropertyValues("zap_id", zapID)
        time?.let {
            addPropertyValues(
                "upload_duration",
                ((System.currentTimeMillis() - it).toDouble() / 1000).roundToInt().toString()
            )
        }
        addPropertyValues("parent_zap_id", parentZapId ?: "")
        addPropertyValues("cover_id", coverId ?: "")
        addPropertyValues("cover_type", coverType ?: "")
        addPropertyValues("attributes", attributes ?: "")
        addPropertyValues("source_cta_sub_type", sourceCtaSubType ?: "")

        analytics?.let {
            addAnalyticsProperties(it)
        }

        val eventName = Analytics.TRACK_POST_NEW_ZAP
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)

        AppsFlyerLib.getInstance().logEvent(mContext, "af_post_zap", null);
    }

    fun trackViewZap(
        zap: ZapDetails,
        time: Long?,
        feedType: String,
        currentPosition: Int,
        xPosition: Int,
        chainLength: Int,
        cachedFeed: Boolean = false,
    ) {
        val eventName = Analytics.TRACK_ZAP_VIEW
        addZapDetailsToProperties(feedType, currentPosition, zap)
        addChainPositionToProperties(feedType, xPosition, chainLength)
        zap.ctaDetails?.let { ctaDetails ->
            addCTADetails(ctaDetails)
        }
        addPropertyValues("anonymous", zap.anonymous.toString())
        addPropertyValues("cached_feed", cachedFeed.toString())
        addTimeElapsedProperty(time)
        zap.analytics?.let {
            addAnalyticsProperties(it)
        }
        addPropertyValues("loaded_state", zap.loadState ?: "shimmer")
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    fun trackScreenShotEvent(
        zap: ZapDetails,
        feedType: String,
        currentPosition: Int?,
        pageId:String?
    ) {
        val eventName = Analytics.TRACK_TAKE_SCREENSHOT
        addZapDetailsToProperties(feedType, currentPosition, zap)
        zap.analytics?.let {
            addAnalyticsProperties(it)
        }
        addPropertyValues("page_id",pageId)

        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    fun trackScreenShotEventOnShareLinkBottomsheet(
        zapId: String,
        feedType: String,
        shareType: String,
        zapAnalyticsObject: JsonObject?
    ) {
        val eventName = Analytics.TRACK_TAKE_SCREENSHOT
        addPropertyValues("zap_id", zapId)
        addPropertyValues("page_type", feedType)
        addPropertyValues("share_type", shareType)

        zapAnalyticsObject?.let {
            addAnalyticsProperties(it)
        }
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    fun trackViewWidget(
        widgetType: String,
        feedRank: Int,
        pageType: String,
        time: Long?,
        widgetName: String?
    ){
        val eventName = Analytics.TRACK_VIEW_WIDGET
        val currentClickCount = Prefs.getInt(USER_INTEREST_WIDGET_CLICK_COUNT, 0)
        val currentImpressionCount = Prefs.getInt(USER_INTEREST_WIDGET_IMPRESSION_COUNT, 0)
        addTimeElapsedProperty(time)
        addPropertyValues("widget_type", widgetType)
        addPropertyValues("page_type", pageType)
        addPropertyValues("widget_feed_rank", (feedRank ).toString())
        addPropertyValues("impression_count", currentImpressionCount.toString())
        addPropertyValues("click_count", currentClickCount.toString())
        addPropertyValues("widget_name", widgetName.toString())
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    fun trackClickWidget(
        widgetType: String,
        feedRank: Int,
        pageType: String,
        clickShowAll: Boolean?
    ) {
        val eventName = Analytics.TRACK_CLICK_WIDGET
        val currentClickCount = Prefs.getInt(USER_INTEREST_WIDGET_CLICK_COUNT, 0)
        val currentImpressionCount = Prefs.getInt(USER_INTEREST_WIDGET_IMPRESSION_COUNT, 0)
        addPropertyValues("widget_type", widgetType)
        addPropertyValues("page_type", pageType)
        addPropertyValues("widget_feed_rank", (feedRank).toString())
        addPropertyValues("impression_count", currentImpressionCount.toString())
        addPropertyValues("click_count", currentClickCount.toString())
        clickShowAll?.let {
            addPropertyValues("click_show_all", clickShowAll.toString())
        }
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    fun trackDismissWidget(
        widgetType: String,
        feedRank: Int,
        pageType: String,
        dismissAction: String,
        allInterestSelectedByUserList: MutableList<UserInterestObject>?,
        time: Long?
    ) {
        val eventName = Analytics.TRACK_DISMISS_WIDGET
        val currentClickCount = Prefs.getInt(USER_INTEREST_WIDGET_CLICK_COUNT, 0)
        val currentImpressionCount = Prefs.getInt(USER_INTEREST_WIDGET_IMPRESSION_COUNT, 0)
        val allSelectedInterestName = JSONArray()
        allInterestSelectedByUserList?.forEach {
            if (it.isSelected)
                allSelectedInterestName.put(it.name)
        }
        addTimeElapsedProperty(time)
        addPropertyValues("widget_type", widgetType)
        addPropertyValues("page_type", pageType)
        addPropertyValues("widget_feed_rank", (feedRank ).toString())
        addPropertyValues("impression_count", currentImpressionCount.toString())
        addPropertyValues("click_count", currentClickCount.toString())
        putJsonArray("interest_selected", allSelectedInterestName)
        addPropertyValues("count_interests", allInterestSelectedByUserList?.size.toString())
        addPropertyValues("dismiss_action", dismissAction)

        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    
    private fun putJsonArray(tag: String, listOfStrings: JSONArray) {
        mixPanelTrackerProperties.put(tag, listOfStrings)
    }

    fun trackInterestDetails(
        allInterestSelectedByUserList: MutableList<UserInterestObject>?,
        newInterestSelectedByUserList: List<UserInterestObject>?,
        feedRank: Int,
        pageType: String,
        widgetType: String,
    ) {
        val allSelectedInterestName = JSONArray()
        allInterestSelectedByUserList?.forEach {
            if (it.isSelected)
                allSelectedInterestName.put(it.name)
        }
        val eventName = Analytics.TRACK_INTEREST_DETAILS
        allInterestSelectedByUserList?.removeAll(newInterestSelectedByUserList ?: emptyList())
        val beforeInterestCount = allInterestSelectedByUserList?.size

        addPropertyValues("before_interest_count", beforeInterestCount.toString())
        addPropertyValues("after_interest_count", allSelectedInterestName.length().toString())
        putJsonArray("interest_selected", allSelectedInterestName)
        addPropertyValues("widget_type", widgetType)
        addPropertyValues("page_type", pageType)
        addPropertyValues("widget_feed_rank", (feedRank ).toString())
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    private fun addAnalyticsProperties(jsonObject: JsonObject) {
        jsonObject.keySet().forEach { key ->
            val value = jsonObject.get(key)
            addPropertyValuesJson(key, value)
        }
    }

    private fun addPropertyValuesJson(key: String, json: JsonElement) {
        try {
            if (json.isJsonPrimitive) {
                mixPanelTrackerProperties.put(key, json.asString)
            } else if (json.isJsonArray) {
                val array = JSONArray()
                json.asJsonArray.forEach {
                    val objects = it.asJsonObject
                    val newObject = JSONObject()
                    objects.keySet().forEach {
                        newObject.put(it,objects.get(it).asString.trim())
                    }
                    array.put(newObject)
                }
                mixPanelTrackerProperties.put(key, array)
            } else if (json.isJsonObject) {
                mixPanelTrackerProperties.put(key, json.asJsonObject)
            }
        } catch (e : Exception) {
            Log.e(TAG, "addPropertyValuesJson: ", )
        }
        firebaseTrackerProperties.add(Property(key, json.toString()))
    }

    private fun addTimeElapsedProperty(time: Long?) {
        time?.let {
            addPropertyValues(
                "duration",
                ((System.currentTimeMillis() - it).toDouble() / 1000).roundToInt().toString()
            )
        }
    }

    private fun addTimeStampProperty() {
        addPropertyValues(
            "timestamp",
            (System.currentTimeMillis().toDouble() / 1000).roundToInt().toString()
        )
    }

    fun trackClickAddZapReaction(
        zapDetails: ZapDetails,
        feedType: String,
        currentPosition: Int,
        xPosition: Int,
        chainLength: Int
    ) {
        addZapDetailsToProperties(feedType, currentPosition, zapDetails)
        addChainPositionToProperties(feedType, xPosition, chainLength)
        zapDetails.analytics?.let {
            addAnalyticsProperties(it)
        }
        val eventName = Analytics.ZAP_CLICK_ADD_REACTION
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    fun trackClickCreateZap(pageType: String) {
        val eventName = Analytics.TRACK_CLICK_CREATE_ZAP
        addPropertyValues("page_type", pageType)
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    fun trackClickViewZapReaction(
        zapDetails: ZapDetails,
        feedType: String,
        currentPosition: Int,
        xPosition: Int,
        chainLength: Int
    ) {
        addZapDetailsToProperties(feedType, currentPosition, zapDetails)
        addChainPositionToProperties(feedType, xPosition, chainLength)
        zapDetails.analytics?.let {
            addAnalyticsProperties(it)
        }
        val eventName = Analytics.ZAP_CLICK_VIEW_REACTION
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    fun trackAddZapReaction(
        zapDetails: ZapDetails, feedType: String, currentPosition: Int,
        reactionKey: String, xPosition: Int, chainLength: Int
    ) {
        addZapDetailsToProperties(feedType, currentPosition, zapDetails)
        addChainPositionToProperties(feedType, xPosition, chainLength)
        addPropertyValues("reaction_type", reactionKey)
        zapDetails.analytics?.let {
            addAnalyticsProperties(it)
        }
        val eventName = Analytics.ZAP_ADD_REACTION
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    fun trackAddZapBack(
        zapDetails: ZapDetails,
        feedType: String,
        currentPosition: Int,
        xPosition: Int,
        chainLength: Int
    ) {
        addZapDetailsToProperties(feedType, currentPosition, zapDetails)
        addChainPositionToProperties(feedType, xPosition, chainLength)
        addPropertyValues("zap_id", zapDetails._id)
        addPropertyValues("subtext", zapDetails.subText ?: "")
        zapDetails.analytics?.let {
            addAnalyticsProperties(it)
        }
        val eventName = Analytics.ZAP_ADD_ZAPBACK
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    fun trackClickPostZap(
        second: Long?,
        parentZapId: String?,
        coverId: String?,
        coverType: String?,
        attributes: String?,
        sourceCtaSubType: String?
    ) {
        val eventName = Analytics.TRACK_CLICK_POST_ZAP
        addTimeElapsedProperty(second)
        addPropertyValues("parent_zap_id", parentZapId ?: "")
        addPropertyValues("cover_id", coverId ?: "")
        addPropertyValues("cover_type", coverType ?: "")
        addPropertyValues("attributes", attributes ?: "")
        addPropertyValues("source_cta_sub_type", sourceCtaSubType ?: "")
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)


        val eventParameters11 =  HashMap<String, Any>();
        eventParameters11["af_convert_event"] = "click_post_zap"
        AppsFlyerLib.getInstance().logEvent(mContext, "af_click_to_convert", eventParameters11);
    }

    fun trackClickRetryPostZap(parentZapId: String) {
        val eventName = Analytics.TRACK_CLICK_RETRY_POST_ZAP
        addPropertyValues("parent_zap_id", parentZapId)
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
        addPropertyValues("zap_id", zapDetails._id)
        addPropertyValues("format", "image")
        addPropertyValues("page_type", feedType)
        if (feedType != ZapContainerFragment.Companion.ZapFeedType.ZAP_DETAILS.feedType) {
            addPropertyValues("feed_rank", (currentPosition ?: 0).toString())
        }
        addPropertyValues("reaction_count", zapDetails.reactions?.count?.toString() ?: "")
        addPropertyValues("zapback_count", zapDetails.zapBackCount?.toString() ?: "")
        addPropertyValues("subtext", zapDetails.subText ?: "")
    }

    private fun addChainPositionToProperties(feedType: String, xPosition: Int, chainLength: Int) {
        if (feedType == ZapContainerFragment.Companion.ZapFeedType.ZAP_DETAILS.feedType) return
        addPropertyValues("chain_position", (xPosition.plus(1)).toString())
        addPropertyValues("chain_length", chainLength.toString())
    }

    fun trackPageViewEvent(pageType: String) {
            val eventName = Analytics.TRACK_PAGE_VIEW
            addPropertyValues("page_type", pageType)
            addTimeStampProperty()
            mContext?.let {
                AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
            }
            AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    private fun getCardHeadersInArray(
        zapFeedChainItem: ZapFeedChainItem,
        maxScroll: Int
    ): JsonArray {
        val namesArray = JsonArray()
        val cards = zapFeedChainItem.cards
        for (i in 0..maxScroll) {
            namesArray.add (cards[i].cardHeader.text)
        }
        return namesArray
    }

    fun trackFeedViewInStateEvent(second: Long?, feedType: String) {
        var eventName = ""
        when (feedType) {
            ZapContainerFragment.Companion.ZapFeedType.HOME.feedType -> {
                eventName = VIEW_CACHED_FRIENDS_FEED
            }
            ZapContainerFragment.Companion.ZapFeedType.EXPLORE.feedType -> {
                eventName = VIEW_CACHED_EXPLORE_FEED
            }
        }
        addTimeElapsedProperty(second)
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)

    }

    fun trackEvent(eventName: String) {
        var eventName = eventName
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)

    }

    fun trackClickEventWithCustomProperties(
        eventName: String,
        pairList: List<Pair<String, String?>>
    ) {
        pairList.forEach {
            it.let {
                addPropertyValues(it.first, it.second)
            }
        }
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }


    fun trackPNClick(
        action: String?,
        title: String,
        messageId: String,
        deviceId: String,
        desc: String,
        analytics: String?
    ) {
        addPropertyValues("title", title)
        addPropertyValues("action", action ?: "")
        addPropertyValues("messageId", messageId)
        addPropertyValues("deviceId", deviceId)
        addPropertyValues("description", desc)
        getStringAsObject(analytics)?.let {
            addAnalyticsProperties(it)
        }
        if (isZapsEnabled()) {
            AnalyticsApiImpl.trackOnMixpanel(Analytics.TRACK_CLICK_PN, mixPanelTrackerProperties)
        }
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(
                mContext,
                Analytics.TRACK_CLICK_PN,
                firebaseTrackerProperties
            )
        }

    }

    fun trackPNReceive(
        action: String?,
        title: String,
        messageId: String,
        deviceId: String,
        description: String?,
        analytics: String?
    ) {
        addPropertyValues("title", title)
        addPropertyValues("action", action ?: "")
        addPropertyValues("messageId", messageId)
        addPropertyValues("deviceId", deviceId)
        addPropertyValues("description", description ?: "")
        getStringAsObject(analytics)?.let {
            addAnalyticsProperties(it)
        }
        if (isZapsEnabled()) {
            AnalyticsApiImpl.trackOnMixpanel(Analytics.TRACK_RECEIVE_PN, mixPanelTrackerProperties)
        }
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(
                mContext,
                Analytics.TRACK_RECEIVE_PN,
                firebaseTrackerProperties
            )
        }
    }

    private fun getStringAsObject(analytics: String?) : JsonObject?{
        try {
            return Gson().fromJson(analytics,JsonObject::class.java)
        } catch (e :Exception) {
            return null
        }
    }

    fun trackZapCTAClick(details: ZapDetails, pageType: String) {
        details._id?.let {
            addPropertyValues("zap_id", it)
        }
        addPropertyValues("page_type", pageType)
        details.ctaDetails?.let { ctaDetails ->
            addCTADetails(ctaDetails)
        }
        details.analytics?.let {
            addAnalyticsProperties(it)
        }
        mContext?.let {
            addPropertyValues("device_id", getUniqueDeviceId(it))
            AnalyticsApiImpl.trackOnFirebase(
                mContext,
                Analytics.TRACK_CLICK_ZAP_CTA,
                firebaseTrackerProperties
            )
        }
        if (isZapsEnabled()) {
            AnalyticsApiImpl.trackOnMixpanel(
                Analytics.TRACK_CLICK_ZAP_CTA,
                mixPanelTrackerProperties
            )
        }
    }

    fun trackClickFollow(
        page_type: String, referrer_page_type: String, referrer_zap_id: String,
        viewing_profile_name: String, viewing_profile_id: String,
        viewing_profile_follow_state: String, my_profile_follow_state: String, isFollow: Boolean,
        widget_type: String? = null, widget_position: Int? = null, widget_feed_rank: Int? = null
    ) {

        addPropertyValues("page_type", page_type)
        addPropertyValues("referrer_page_type", referrer_page_type)
        addPropertyValues("referrer_zap_id", referrer_zap_id)
        addPropertyValues("viewing_profile_name", viewing_profile_name)
        addPropertyValues("viewing_profile_id", viewing_profile_id)
        addPropertyValues("viewing_profile_follow_state", viewing_profile_follow_state)
        addPropertyValues("my_profile_follow_state", my_profile_follow_state)
        widget_type?.let {
            addPropertyValues("widget_type", it)
        }
        widget_position?.let {
            addPropertyValues("widget_position", (it + 1).toString())
        }
        widget_feed_rank?.let {
            addPropertyValues("widget_feed_rank", (it + 1).toString())
        }

        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(
                mContext,
                if (isFollow) Analytics.TRACK_CLICK_FOLLOW else Analytics.TRACK_CLICK_UNFOLLOW,
                firebaseTrackerProperties
            )
        }
//        if (isZapsEnabled()) {
            AnalyticsApiImpl.trackOnMixpanel(
                if (isFollow) Analytics.TRACK_CLICK_FOLLOW else Analytics.TRACK_CLICK_UNFOLLOW,
                mixPanelTrackerProperties
            )
//        }
    }

    fun trackFollowAPI(
        page_type: String,
        referrer_page_type: String,
        referrer_zap_id: String,
        viewing_profile_name: String,
        viewing_profile_id: String,
        viewing_profile_follow_state: String,
        my_profile_follow_state: String,
        isFollow: Boolean,
        analytics: JsonObject?
    ) {

        addPropertyValues("page_type", page_type)
        addPropertyValues("referrer_page_type", referrer_page_type)
        addPropertyValues("referrer_zap_id", referrer_zap_id)
        addPropertyValues("viewing_profile_name", viewing_profile_name)
        addPropertyValues("viewing_profile_id", viewing_profile_id)
        addPropertyValues("viewing_profile_follow_state", viewing_profile_follow_state)
        addPropertyValues("my_profile_follow_state", my_profile_follow_state)

        analytics?.get(viewing_profile_id)?.let {
            addAnalyticsProperties(it.asJsonObject)
        }

        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(
                mContext,
                if (isFollow) Analytics.TRACK_FOLLOW else Analytics.TRACK_UNFOLLOW,
                firebaseTrackerProperties
            )
        }
        if (isZapsEnabled()) {
            AnalyticsApiImpl.trackOnMixpanel(
                if (isFollow) Analytics.TRACK_FOLLOW else Analytics.TRACK_UNFOLLOW,
                mixPanelTrackerProperties
            )
        }
    }


    fun trackClickFollowAction(
        page_type: String, referrer_page_type: String, referrer_zap_id: String,
        viewing_profile_name: String, viewing_profile_id: String,
        viewing_profile_follow_state: String, my_profile_follow_state: String, isConfirm: Boolean,
        analytics: JsonObject?
    ) {

        addPropertyValues("page_type", page_type)
        addPropertyValues("referrer_page_type", referrer_page_type)
        addPropertyValues("referrer_zap_id", referrer_zap_id)
        addPropertyValues("viewing_profile_name", viewing_profile_name)
        addPropertyValues("viewing_profile_id", viewing_profile_id)
        addPropertyValues("viewing_profile_follow_state", viewing_profile_follow_state)
        addPropertyValues("my_profile_follow_state", my_profile_follow_state)

        analytics?.let {
            addAnalyticsProperties(it)
        }

        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(
                mContext,
                if (isConfirm) Analytics.TRACK_CLICK_FOLLOW_CONFIRM else Analytics.TRACK_CLICK_FOLLOW_REJECT,
                firebaseTrackerProperties
            )
        }
        if (isZapsEnabled()) {
            AnalyticsApiImpl.trackOnMixpanel(
                if (isConfirm) Analytics.TRACK_CLICK_FOLLOW_CONFIRM else Analytics.TRACK_CLICK_FOLLOW_REJECT,
                mixPanelTrackerProperties
            )
        }
    }

    private fun addCTADetails(ctaDetails: CTADetails) {
        addPropertyValues("cta_text", ctaDetails.text ?: "")
        addPropertyValues("cta_type", ctaDetails.type ?: "")
        addPropertyValues("cta_subtype", ctaDetails.subType ?: "")
    }

    fun trackPageViewDuration(
        eventName: String,
        startTime: Long?,
        zap_id: String?,
        whose_profile: String?
    ) {
            addTimeElapsedProperty(startTime)
            zap_id?.let {
                addPropertyValues("zap_id", it)
            }
            whose_profile?.let {
                addPropertyValues("whose_profile", it)
            }
            mContext?.let {
                AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
            }
            AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    fun trackProfileViewDuration(
        eventName: String,
        startTime: Long?,
        referrer_zap_id: String?,
        referrer_page_type: String?,
        analytics: JsonObject?,
        whose_profile: String
    ) {
        if (isZapsEnabled()) {
            addTimeElapsedProperty(startTime)
            referrer_page_type?.let {
                addPropertyValues("referrer_page_type", it)
            }
            referrer_zap_id?.let {
                addPropertyValues("referrer_zap_id", it)
            }
            addPropertyValues("whose_profile", whose_profile)
            analytics?.let {
                addAnalyticsProperties(it)
            }
            mContext?.let {
                AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
            }
            AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
        }
    }


    fun trackPageViewDurationWithCount(
        eventName: String,
        startTime: Long?,
        pairList: List<Pair<String, String?>>?
    ) {
        if (isZapsEnabled()) {
            addTimeElapsedProperty(startTime)
            pairList?.forEach {
                it.let {
                    addPropertyValues(it.first, it.second)
                }
            }

            mContext?.let {
                AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
            }
            AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
        }
    }

    fun trackPNPermissionEvent(eventName: String) {
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(it, eventName, firebaseTrackerProperties)
        }
    }

    fun trackClickInvite(referrerName: String, referrerNumber: String, state: String) {
        val eventName = "click_invite"
        addPropertyValues("referee_name", referrerName)
        addPropertyValues("referee_number", "$referrerNumber")
        addPropertyValues("button_state", state)
        addTimeStampProperty()
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    fun trackInviteAll(eventName: String) {
        addTimeStampProperty()
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    fun trackInviteViaPlatform(platformName: String) {
        val eventName = "click_social_sharing_invite"
        addTimeStampProperty()
        addPropertyValues("platform", platformName)

        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    var isZapsEnabled: Boolean? = null

    private fun isZapsEnabled(): Boolean {
        return if (isZapsEnabled != null) {
            isZapsEnabled!!
        } else if (AuthPrefsUtil.isUserTokenPresent()) {
            isZapsEnabled = Prefs.getBoolean(FEATURE_ZAPS)
            isZapsEnabled!!
        } else {
            false
        }
    }

    fun trackZapFeedWidgetClick(
        widgetType: String,
        feedType: String,
        feedPosition: Int,
        widgetPosition: Int,
        totalWidgetCards: Int,
        widgetName: String
    ) {
        addPropertyValues("widget_position", widgetPosition.toString())
        addPropertyValues("total_widget_cards", totalWidgetCards.toString())
        addPropertyValues("widget_name", widgetName)
        trackClickWidget(widgetType, feedPosition, feedType, false)
    }

    fun trackBannerViewWidget(
        yPosition: Int,
        feed: String,
        duration: Long,
        widgetName: String?,
        maxScroll: Int?,
        size: Int,
        zapFeedChainItem: ZapFeedChainItem
    ) {
        if (maxScroll == null || maxScroll > zapFeedChainItem.cards.size -1) {
            return
        }

        addPropertyValues("max_widget_scroll_position", maxScroll.toString())
        addPropertyValues("total_widget_cards", size.toString())
        addPropertyValueLists("cardheader", getCardHeadersInArray(zapFeedChainItem, maxScroll ?: 1))
        trackViewWidget(ZapType.BANNER.type, yPosition, feed, duration, widgetName)
    }
    
    

    fun logDeleteZap(
        zap_id: String?,
        page_type: String,
        feed_rank: Int,
        chain_position: Int,
        chain_length: Int,
        reaction_count: String,
        zapback_count: String,
        cta_text: String,
        timestamp: Long?,
        subtext: String?,
        analytics: JsonObject?
    ) {
        val eventName = "delete_zap"
        addTimeElapsedProperty(timestamp)
        addPropertyValues("zap_id", zap_id)
        addPropertyValues("page_type", page_type)
        addPropertyValues("feed_rank", feed_rank.toString())
        addPropertyValues("chain_position", chain_position.toString())
        addPropertyValues("chain_length", chain_length.toString())
        addPropertyValues("reaction_count", reaction_count)
        addPropertyValues("zapback_count", zapback_count)
        addPropertyValues("cta_text", cta_text)
        addPropertyValues("subtext", subtext)

        analytics?.let {
            addAnalyticsProperties(it)
        }

        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)

    }

    fun trackApiRequest(pageType: String, url: String) {
        val eventName = "api_request"
        addPropertyValues("page_type",pageType)
        addPropertyValues("url",url)
        AnalyticsApiImpl.trackOnMixpanel(eventName,mixPanelTrackerProperties)
    }

    fun trackNoInternetToast(api: String) {
        addPropertyValues("api", api)
        AnalyticsApiImpl.trackOnMixpanel("no_internet_toast",mixPanelTrackerProperties)
    }

    fun trackAutoFillEvent(
        type: String,
        pagetype: String,
        default_phone_number: String,
        formatted_phone_number: String,
        continue_button_state: Boolean,
        countryPhoneCode: String
    ) {
        val eventName = "autofill_details"
        addPropertyValues("type", type)
        addPropertyValues("page_type", pagetype)
        addPropertyValues("default_phone_number", default_phone_number)
        addPropertyValues("formatted_phone_number", formatted_phone_number)
        addPropertyValues("continue_button_state", continue_button_state.toString())
        addPropertyValues("formatted_country_code", countryPhoneCode)

        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    fun trackViewAutoFIllLauncher(pageType: String) {
        val eventName = "view_phonenumber_autofill_toast"
        addPropertyValues("page_type", pageType)
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

}