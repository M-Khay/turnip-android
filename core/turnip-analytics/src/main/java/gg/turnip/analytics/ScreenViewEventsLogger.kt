package gg.turnip.analytics

import android.content.Context
import com.appsflyer.AppsFlyerLib
import gg.turnip.analytics.AnalyticsConstants.CLICK_COVER
import gg.turnip.analytics.AnalyticsConstants.CLICK_SEE_ALL
import org.json.JSONObject
import kotlin.math.roundToInt

class ScreenViewEventsLogger(val context: Context?) {
    val firebaseTrackerProperties = mutableListOf<Property>()

   
    private fun addPropertyValues(property: String, value: String) {
        firebaseTrackerProperties.add(Property(property, value))
    }

    private fun addTimeElapsedProperty(time: Long?) {

    }

    fun addUserProperties(profile: String, user: String) {
        firebaseTrackerProperties.add(Property("profile_id", profile))
        firebaseTrackerProperties.add(Property("user_id", user))
    }

    fun trackPageViewEvent(pageType: String, profile: String, user: String) {
        val eventName = "page_view"
        addPropertyValues("page_type", pageType)
        addUserProperties(profile, user)
        context?.let {
            AnalyticsApiImpl.trackOnFirebase(it, eventName, firebaseTrackerProperties)
        }
    }


    fun trackCoverPageViewEvent(
        pageType: String,
        coverClassName: String,
        coverClassId: String,
        coverCategoryName: String?,
        coverCategoryId: String?,
        profile: String,
        user: String
    ) {
        val eventName = "page_view"
        addPropertyValues("page_type", pageType)
        addPropertyValues("cover_class_name", coverClassName)
        addPropertyValues("cover_class_id", coverClassId)
        coverCategoryName?.let { addPropertyValues("cover_category_name", it) }
        coverCategoryId?.let { addPropertyValues("cover_category_id", it) }
        addUserProperties(profile, user)
        context?.let {
            AnalyticsApiImpl.trackOnFirebase(it, eventName, firebaseTrackerProperties)
        }

    }


    fun trackSeeAllCoverEvent(
        coverClassName: String,
        coverClassId: String,
        coverCategoryName: String?,
        coverCategoryId: String?,
        position: String,
        profile: String,
        user: String
    ) {
        val eventName = CLICK_SEE_ALL
        addPropertyValues("cover_class_name", coverClassName)
        addPropertyValues("cover_class_id", coverClassId)
        addPropertyValues("cover_category_feed_rank", position)
        coverCategoryName?.let { addPropertyValues("cover_category_name", it) }
        coverCategoryId?.let { addPropertyValues("cover_category_id", it) }
        addUserProperties(profile, user)
        
        context?.let {
            AnalyticsApiImpl.trackOnFirebase(it, eventName, firebaseTrackerProperties)
        }

    }


    fun trackClickCoverEvent(
        coverId: String,
        coverClassName: String,
        coverClassId: String,
        coverCategoryName: String?,
        coverCategoryId: String?,
        pageType: String?,
        coverIndex: String?,
        coverCategoryFeedIndex: String?,
        max_face_count: Int,
        min_face_count: Int,
        profile: String,
        user: String
    ) {
        val eventName = CLICK_COVER
        addPropertyValues("cover_id", coverId)
        if (pageType != null) {
            addPropertyValues("page_type", pageType)
        }
        addPropertyValues("cover_class_name", coverClassName)
        addPropertyValues("cover_class_id", coverClassId)
        coverIndex?.let { addPropertyValues("cover_index", it) }
        coverCategoryFeedIndex?.let { addPropertyValues("cover_category_feed_rank", it) }
        coverCategoryName?.let { addPropertyValues("cover_category_name", it) }
        coverCategoryId?.let { addPropertyValues("cover_category_id", it) }
        addPropertyValues("max_face_count",max_face_count.toString())
        addPropertyValues("min_face_count",min_face_count.toString())
        addUserProperties(profile, user)
        
        context?.let {
            AnalyticsApiImpl.trackOnFirebase(it, eventName, firebaseTrackerProperties)
            AppsFlyerLib.getInstance().logEvent(context, "af_click_cover", null);
        }


    }


    fun trackPageViewDuration(eventName: String, startTime: Long?, profile: String, user: String) {
        addTimeElapsedProperty(startTime)
        addUserProperties(profile, user)
        context?.let {
            AnalyticsApiImpl.trackOnFirebase(it, eventName, firebaseTrackerProperties)
        }

    }

    fun trackCoverPageViewDuration(
        eventName: String,
        startTime: Long?,
        coverClassName: String,
        coverClassId: String,
        coverCategoryName: String?,
        coverCategoryId: String?,
        feedScrollPosition :Int,
        profile: String,
        user: String
    ) {
        addTimeElapsedProperty(startTime)

        addPropertyValues("cover_class_name", coverClassName)
        addPropertyValues("cover_class_id", coverClassId)
        addPropertyValues("max_feed_scroll_position", feedScrollPosition.toString())
        if (coverCategoryName != null) {
            addPropertyValues("cover_category_name", coverCategoryName)
        }
        if (coverCategoryId != null) {
            addPropertyValues("cover_category_id", coverCategoryId)
        }
        addUserProperties(profile, user)
        context?.let {
            AnalyticsApiImpl.trackOnFirebase(it, eventName, firebaseTrackerProperties)
        }

    }


}