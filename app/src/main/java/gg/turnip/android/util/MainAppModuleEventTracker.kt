package gg.turnip.android.util

import android.content.Context
import com.turnipstyle.util.RandomUtils
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.android.util.AnalyticsConstants.TRACK_PAGE_VIEW
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.auth.util.Constants
import gg.turnip.auth.util.Prefs
import org.json.JSONObject
import java.sql.Timestamp
import kotlin.math.roundToInt

class MainAppModuleEventTracker (context: Context?) {
    private val mContext: Context?
    val firebaseTrackerProperties = mutableListOf<Property>()
    val mixPanelTrackerProperties = JSONObject()

    init {
        mContext = context
        mContext?.let { addPropertyValues("device_id", RandomUtils.getUniqueDeviceId(mContext)) }


    }

    private fun addPropertyValues(property: String, value: String) {
        mixPanelTrackerProperties.put(property, value)
        firebaseTrackerProperties.add(Property(property, value))
    }

    fun trackPageViewEvent(
        pageType: String,
        timeStamp: Long,
        extraProperties: Map<String, String>? = null
        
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
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }


    fun trackPageViewDuration(
        eventName: String,
        startTime: Long?,
        extraProperties: Map<String, String>? = null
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
            AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    private fun addTimeElapsedProperty(time: Long?) {
        time?.let {
            addPropertyValues(
                "duration",
                ((System.currentTimeMillis() - it).toDouble() / 1000).roundToInt().toString()
            )
        }
    }

    fun trackViewToast(eventName: String,extraProperties: Map<String, String>? = null) {
        extraProperties?.let {
            it.forEach { entry ->
                addPropertyValues(entry.key, entry.value)
            }
        }

        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

    fun trackClickEvent(eventName: String,eventProperties: Map<String, String>? = null) {
        eventProperties?.let {
            it.forEach { entry ->
                addPropertyValues(entry.key, entry.value)
            }
        }
        mContext?.let {
            AnalyticsApiImpl.trackOnFirebase(mContext, eventName, firebaseTrackerProperties)
        }
        AnalyticsApiImpl.trackOnMixpanel(eventName, mixPanelTrackerProperties)
    }

}
