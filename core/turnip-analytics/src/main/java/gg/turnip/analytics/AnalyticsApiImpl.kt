package gg.turnip.analytics

import android.content.Context
import com.segment.analytics.Analytics

class AnalyticsApiImpl : AnalyticsApi {

    override fun register(context: Context) {
        // Create an analytics client with the given context and Segment write key.
        val analytics: Analytics = Analytics.Builder(
            context,
            "rXSpqJIX58Z43YFF8ITL7C9U9qMiuTsG"
        ) // Enable this to record certain application events automatically!
            .trackApplicationLifecycleEvents()
            .recordScreenViews()
            .build()
        // Set the initialized instance as a globally accessible instance.
        Analytics.setSingletonInstance(analytics)
    }
}