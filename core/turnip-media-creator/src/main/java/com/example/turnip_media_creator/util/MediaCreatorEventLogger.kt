package com.example.turnip_media_creator.util

import android.content.Context
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.auth.util.Constants
import gg.turnip.auth.util.Prefs
import org.json.JSONObject

class MediaCreatorEventLogger (context: Context?) {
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
        mixPanelTrackerProperties.put(property, value)
        firebaseTrackerProperties.add(Property(property, value))
    }

    var isZapsEnabled : Boolean? = null

    fun isZapsEnabled() : Boolean {
        return if (isZapsEnabled != null) {
            isZapsEnabled!!
        } else if (AuthPrefsUtil.isUserTokenPresent()) {
            isZapsEnabled = Prefs.getBoolean(Constants.FEATURE_ZAPS)
            isZapsEnabled!!
        } else {
            false
        }
    }

    fun trackPageViewEvent(pageType: String) {
        if (isZapsEnabled()) {
            val eventName = AnalyticsEvents.TRACK_PAGE_VIEW
            addPropertyValues("page_type",pageType)
            mContext?.let {
                AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
            }
            AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
        }
    }

    fun trackClickEvent(pageType: String, eventName : String) {
        if (isZapsEnabled()) {
            addPropertyValues("page_type",pageType)
            mContext?.let {
                AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
            }
            AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
        }
    }

    fun trackOpenEditor(coverProperty : String,imageInput : String,coverId : String, coverType : String,anonymous : String) {
        if (isZapsEnabled()) {
            val event = AnalyticsEvents.TRACK_OPEN_EDITOR
            addPropertyValues("cover_property",coverProperty)
            addPropertyValues("image_input",imageInput)
            addPropertyValues("cover_id",coverId)
            addPropertyValues("cover_type",coverType)
            addPropertyValues("anonymous", anonymous)
            mContext?.let {
                AnalyticsApiImpl.trackOnFirebase(mContext, event, firebaseTrackerProperties)
            }
            AnalyticsApiImpl.trackOnMixpanel(event, mixPanelTrackerProperties)
        }
    }
}

object AnalyticsEvents {
    const val TRACK_PAGE_VIEW = "page_view"
    const val TRACK_CLICK_CAMERA = "click_camera"
    const val TRACK_CLICK_IMAGE_WEB_SEARCH = "click_image_web_search"
    const val TRACK_CLICK_GALLERY = "click_gallery"
    const val TRACK_OPEN_EDITOR = "open_editor"

}