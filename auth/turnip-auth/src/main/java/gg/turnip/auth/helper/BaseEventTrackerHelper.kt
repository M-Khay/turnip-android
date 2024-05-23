package gg.turnip.auth.helper

import android.content.Context
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.auth.util.Constants.FEATURE_ZAPS
import gg.turnip.auth.util.Prefs
import org.json.JSONObject
import kotlin.math.roundToInt

class BaseEventTrackerHelper(context: Context?) {
    private val mContext: Context?
    val firebaseTrackerProperties = mutableListOf<Property>()
    val mixPanelTrackerProperties = JSONObject()

    companion object {
        val TAG = BaseEventTrackerHelper.javaClass.name
    }

    init {
        mContext = context
        firebaseTrackerProperties.add(Property("profile", AuthPrefsUtil.getPrimaryClubId()))
        firebaseTrackerProperties.add(Property("user", AuthPrefsUtil.getUserId()))
        mixPanelTrackerProperties.put("profile_id", AuthPrefsUtil.getPrimaryClubId())
        mixPanelTrackerProperties.put("user_id", AuthPrefsUtil.getUserId())
        mixPanelTrackerProperties.put("subscription_status", if (AuthPrefsUtil.isPrimaryClubAiSubscribed()) "pro" else "free" )
        mixPanelTrackerProperties.put("subscription_tier", AuthPrefsUtil.getSubscriptionTier())

    }

    private fun addPropertyValues(property: String, value: String?) {
        mixPanelTrackerProperties.put(property, value)
        value?.let {
            firebaseTrackerProperties.add(Property(property, it))
        }
    }

    private fun addAnalyticsProperties(jsonObject: JsonObject) {
        jsonObject.keySet().forEach { key ->
            val value = jsonObject.get(key)
            addPropertyValuesJson(key, value)
        }
    }

    private fun addPropertyValuesJson(key: String, json: JsonElement) {
        mixPanelTrackerProperties.put(key, json)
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

    fun trackEvent(eventName: String) {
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

    fun trackPageViewDuration(
        eventName: String,
        startTime: Long?,
        zap_id: String?,
        whose_profile: String?
    ) {
        if (isZapsEnabled()) {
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

    fun trackClickCover(
        coverId: String,
        coverCategoryTab: String,
        coverCategory: List<String>?,
        coverIndex: String
    ) {
        addPropertyValues("cover_id", coverId)
        addPropertyValues("cover_category_tab", coverCategoryTab)
        addPropertyValues("cover_category", coverCategory.toString())
        addPropertyValues("cover_index", coverIndex)

        val eventName = "click_cover"
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    fun trackViewCoverCategory(categoryTab: String, startTime: Long) {
        addPropertyValues("category_tab", categoryTab)
        addTimeElapsedProperty(startTime)

        val eventName = "view_creation_page_covers"
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    fun trackNoInternetToast(api: String) {
        addPropertyValues("api", api)
        AnalyticsApiImpl.trackOnMixpanel("no_internet_toast",mixPanelTrackerProperties)
    }
}
