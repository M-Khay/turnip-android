package gg.turnip.android.util

import android.content.Context
import com.turnipstyle.util.RandomUtils
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.android.util.AnalyticsConstants.TRACK_PAGE_VIEW
import org.json.JSONObject
import kotlin.math.roundToInt

class MainAppModuleEventTracker(context: Context?) {
    private val mContext: Context?
    val firebaseTrackerProperties = mutableListOf<Property>()
    
    init {
        mContext = context
        mContext?.let { addPropertyValues("device_id", RandomUtils.getUniqueDeviceId(mContext)) }
        
        
    }
    
    private fun addPropertyValues(property: String, value: Any) {
        if (value is String)
            firebaseTrackerProperties.add(Property(property, value))
    }
    
    fun trackPageViewEvent(
        pageType: String,
        timeStamp: Long,
        extraProperties: Map<String, Any>? = null
    ) {
        val eventName = TRACK_PAGE_VIEW
        addPropertyValues("page_type", pageType)
        addPropertyValues("timestamp", timeStamp.toString())
        extraProperties?.let {
            it.forEach { entry ->
                addPropertyValues(entry.key, entry.value)
            }
        }
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        
    }
    
    
    fun trackPageViewDuration(
        eventName: String,
        startTime: Long?,
        extraProperties: Map<String, Any>? = null
    ) {
        addTimeElapsedProperty(startTime)
        extraProperties?.let {
            it.forEach { entry ->
                addPropertyValues(entry.key, entry.value)
            }
        }
        
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        
    }
    
    private fun addTimeElapsedProperty(time: Long?) {
        time?.let {
            addPropertyValues(
                "duration",
                ((System.currentTimeMillis() - it).toDouble() / 1000).roundToInt().toString()
            )
        }
    }
    
    fun trackViewEvent(eventName: String, extraProperties: Map<String, String>? = null) {
        extraProperties?.let {
            it.forEach { entry ->
                addPropertyValues(entry.key, entry.value)
            }
        }
        
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        
    }
    
    fun trackClickEvent(eventName: String, eventProperties: Map<String, String>? = null) {
        eventProperties?.let {
            it.forEach { entry ->
                addPropertyValues(entry.key, entry.value)
            }
        }
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        
    }
    
}
