package gg.turnip.analytics

import android.content.Context
import android.util.Log
import com.facebook.appevents.AppEventsLogger
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.ktx.logEvent
import org.json.JSONObject
import java.util.Currency

object AnalyticsApiImpl : AnalyticsApi {

    var fbEventsLogger: AppEventsLogger? = null

    val mixpanelLogger = MixpanelLogger()

    override fun register(context: Context) {
        // Create an analytics client with the given context and Segment write key.
//        val analytics: Analytics = Analytics.Builder(
//            context,
//            "rXSpqJIX58Z43YFF8ITL7C9U9qMiuTsG"
//        ) // Enable this to record certain application events automatically!
//            .trackApplicationLifecycleEvents()
//            //  .recordScreenViews()
//            .build()
//        // Set the initialized instance as a globally accessible instance.
//            //Analytics.setSingletonInstance(analytics)
//        Log.e("AnalyticsApiImpl", "Initialize")
         mixpanelLogger.createInstance(context)
    }


    override fun setScreen(context: Context, category: String, name: String) {
        Log.e("AnalyticsApiImpl screen", "$category $name")
        //Analytics.with(context).screen(category, name, null, null)
    }

    override fun setScreen(context: Context, category: String, name: String, property: Property?) {
        Log.e(
            "AnalyticsApiImpl screen",
            category + " " + name + " Prop- " + property!!.key + " " + property!!.value
        )

//        Analytics.with(context)
//            .screen(category, name, Properties().putValue(property!!.key, property.value), null)
    }

    override fun setAlias(context: Context, newId: String) {
        Log.e(
            "AnalyticsApiImpl alias",
            newId
        )
//        Analytics.with(context).alias(newId)
//        Analytics.with(context).flush()
    }

    override fun setIdentify(context: Context, newId: String) {
        Log.e(
            "AnalyticsApiImpl", " identify " +
                    newId
        )
//        Analytics.with(context).identify(newId)
    }

    override fun setIdentify(context: Context, newId: String, traits: List<Trait>) {
        Log.e(
            "AnalyticsApiImpl ", "Identify - " +
                    newId + " " + traits.toString()
        )

//        val _traits = Traits()
//        for (trait in traits) _traits.putValue(trait.key, trait.value)
//        Analytics.with(context).identify(
//            newId,
//            _traits,
//            null
//        )
    }


    override fun track(context: Context, name: String) {
        Log.e(
            "AnalyticsApiImpl ", "track - " +
                    name
        )
        try {
            //Analytics.with(context).track(name)
            trackOnFirebase(context, name)
        } catch (e: Exception) {
            Log.e("AnalyticsApiImpl", "Analytics track exception " + e.printStackTrace())
        }

    }

    override fun track(context: Context, name: String, property: Property) {
        Log.e(
            "AnalyticsApiImpl ", "track - " +
                    name + "  " + property.toString()
        )
        //Analytics.with(context).track(name, Properties().putValue(property!!.key, property.value))
        trackOnFirebase(context, name, property)
    }

    override fun trackOnFirebase(context: Context, name: String, property: Property?) {
        if (property == null) {
            trackOnFirebase(context, name)
        } else {
            FirebaseAnalytics.getInstance(context).logEvent(name) {
                param(property.key, property.value)
            }
        }
    }

    override fun trackOnFirebase(context: Context, name: String, property: List<Property>) {
        FirebaseAnalytics.getInstance(context).logEvent(name) {
            property.forEach {
                param(it.key, it.value)
            }
            param("timestamp", System.currentTimeMillis())
        }
    }

    override fun trackOnFacebook(context: Context, name: String) {
        getFBEventsLogger(context).logEvent(name)
    }

    override fun trackPurchaseOnFacebook(context: Context, amount: Int, currency: Currency) {
        getFBEventsLogger(context).logPurchase(amount.toBigDecimal(), currency)
    }

    override fun setMixpanelUserID(userId: String) {
        mixpanelLogger.setUserId(userId)
    }

    override fun setMixPanelUserProperty(userPropertyMap: Map<String, String?>) {
        mixpanelLogger.setUserProperties(userPropertyMap)

    }

    // only to be done once when the user logs in.
    override fun setMixPanelUserPropertyOnce(userPropertyMap: Map<String, String?>) {
        Log.d("mixpanelLogger", "setMixPanelUserPropertyOnce: $userPropertyMap")
        mixpanelLogger.setUserPropertiesOnce(userPropertyMap)
    }

    override fun setMixPanelUserObjectOnce(key : String, value :  Map<String,String>) {
        Log.d("mixpanelLogger", "setMixPanelUserPropertyOnce: $key $value")
        mixpanelLogger.setUserPropertiesObjectOnce(key = key, value = value)
    }


    override fun trackOnMixpanel(event: String, properties: JSONObject) {
        mixpanelLogger.track(event, properties)
    }

    override fun optInMixpanel(optIn: Boolean,context: Context) {
        mixpanelLogger.optInTracking(optIn,context)
    }

    private fun trackOnFirebase(context: Context, name: String) {
        FirebaseAnalytics.getInstance(context).logEvent(name, null)
    }

    override fun track(context: Context, name: String, properties: List<Property>) {
        Log.e(
            "AnalyticsApiImpl ", "track - " +
                    name + "  " + properties.toString()

        )

//        val _properties = Properties()
//        for (property in properties)
//            _properties.putValue(property.key, property.value)
//
//        Analytics.with(context).track(
//            name,
//            _properties,
//            null
//        )
    }

    override fun trackInstallAttribute(
        context: Context,
        name: String,
        utm_campaign: String,
        utm_source: String,
        utm_medium: String,
        properties: List<Property>
    ) {

        Log.e("AnalyticsApiImpl ", "track - $name")

//        val _properties = Properties()
//        val CAMPAIGN = "campaign"
//        val campaign = AnalyticsContext.Campaign()
//        campaign.putName(utm_campaign)
//        campaign.putSource(utm_source)
//        campaign.putMedium(utm_medium)
//
//        _properties[CAMPAIGN] = campaign
//
//        for (property in properties)
//            _properties.putValue(property.key, property.value)
//
//        Analytics.with(context).track(
//            name,
//            _properties,
//            null
//        )
    }


    override fun reset(context: Context) {
        Log.e(
            "AnalyticsApiImpl ", "reset"
        )
        //Analytics.with(context).reset()
    }

    fun getFBEventsLogger(context: Context): AppEventsLogger {
        if (fbEventsLogger == null) {
            fbEventsLogger = AppEventsLogger.newLogger(context)
        }
        return fbEventsLogger!!
    }


}