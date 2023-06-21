package gg.turnip.analytics

import android.content.Context
import org.json.JSONObject
import kotlin.math.roundToInt

class ScreenViewEventsLogger(val context: Context?) {
    val firebaseTrackerProperties = mutableListOf<Property>()
    val mixPanelTrackerProperties = JSONObject()

    private fun addPropertyValues(property: String, value: String) {
        mixPanelTrackerProperties.put(property,value)
        firebaseTrackerProperties.add(Property(property,value))    }

    private fun addTimeElapsedProperty(time: Long?) {
        time?.let {
            addPropertyValues("duration", ((System.currentTimeMillis() - it).toDouble() / 1000).roundToInt().toString())
        }
    }

    fun addUserProperties(profile: String, user: String) {
        firebaseTrackerProperties.add(Property("profile", profile))
        firebaseTrackerProperties.add(Property("user", user))
        mixPanelTrackerProperties.put("profile", profile)
        mixPanelTrackerProperties.put("user", user)
    }

    fun trackPageViewEvent(pageType: String, profile: String, user : String) {
            val eventName = "page_view"
            addPropertyValues("page_type",pageType)
            addUserProperties(profile,user)
        context?.let {
                AnalyticsApiImpl.trackOnFirebase(it, eventName, firebaseTrackerProperties)
            }
            AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    fun trackPageViewDuration(eventName: String,startTime: Long?, profile: String, user : String) {
        addTimeElapsedProperty(startTime)
        addUserProperties(profile,user)
        context?.let {
                AnalyticsApiImpl.trackOnFirebase(it, eventName, firebaseTrackerProperties)
            }
            AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }


}