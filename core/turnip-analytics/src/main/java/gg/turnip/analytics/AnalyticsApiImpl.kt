package gg.turnip.analytics

import android.content.Context
import com.segment.analytics.Analytics
import com.segment.analytics.Properties
import com.segment.analytics.Traits

object AnalyticsApiImpl : AnalyticsApi {

    override fun register(context: Context) {
        // Create an analytics client with the given context and Segment write key.
        val analytics: Analytics = Analytics.Builder(
            context,
            "rXSpqJIX58Z43YFF8ITL7C9U9qMiuTsG"
        ) // Enable this to record certain application events automatically!
            .trackApplicationLifecycleEvents()
          //  .recordScreenViews()
            .build()
        // Set the initialized instance as a globally accessible instance.
        Analytics.setSingletonInstance(analytics)
    }

    override fun setScreen(context: Context, category: String, name: String) {
        Analytics.with(context).screen(category, name, null, null)
    }

    override fun setScreen(context: Context, category: String, name: String, property: Property?) {
        Analytics.with(context)
            .screen(category, name, Properties().putValue(property!!.key, property.value), null)
    }

    override fun setAlias(context: Context, newId: String) {
        Analytics.with(context).alias(newId)
    }

    override fun setIdentify(context: Context, newId: String) {
        Analytics.with(context).identify(newId)
    }

    override fun setIdentify(context: Context, newId: String, traits: List<Trait>) {
        val _traits = Traits()
        for (trait in traits) _traits.putValue(trait.key, trait.value)
        Analytics.with(context).identify(
            newId,
            _traits,
            null
        )
    }


    override fun track(context: Context, name: String) {
        Analytics.with(context).track(name)

    }

    override fun track(context: Context, name: String, property: Property?) {
        Analytics.with(context).track(name, Properties().putValue(property!!.key, property.value))
    }

    override fun track(context: Context, name: String, properties: List<Property>) {
        val _properties = Properties()
        for (property in properties)
            _properties.putValue(property.key, property.value)

        Analytics.with(context).track(
            name,
            _properties,
            null
        )
    }

    override fun reset(context: Context) {
        Analytics.with(context).reset()
    }


}