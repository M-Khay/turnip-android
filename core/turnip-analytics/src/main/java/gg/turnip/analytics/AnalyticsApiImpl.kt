package gg.turnip.analytics

import android.content.Context
import android.util.Log
import androidx.annotation.Keep
import com.facebook.appevents.AppEventsLogger
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.ktx.logEvent
import org.json.JSONObject
import java.util.Currency

@Keep
object AnalyticsApiImpl : AnalyticsApi {

    var fbEventsLogger: AppEventsLogger? = null

    val mixpanelLogger = MixpanelLogger()

    override fun register(context: Context) {
         mixpanelLogger.createInstance(context)
    }


    override fun setScreen(context: Context, category: String, name: String) {
        Log.e("AnalyticsApiImpl screen", "$category $name")
    }

    override fun setScreen(context: Context, category: String, name: String, property: Property?) {
        Log.e(
            "AnalyticsApiImpl screen",
            category + " " + name + " Prop- " + property!!.key + " " + property!!.value
        )
    }

    override fun setAlias(context: Context, newId: String) {
        Log.e(
            "AnalyticsApiImpl alias",
            newId
        )
    }


    override fun track(context: Context, name: String) {
        Log.e(
            "AnalyticsApiImpl ", "track - " +
                    name
        )
        try {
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

    override fun setMixPanelUserObjectOnce(value: JSONObject) {
        Log.d("mixpanelLogger", "setMixPanelUserPropertyOnce: $value")
        mixpanelLogger.setUserPropertiesObjectOnce(value = value)
    }

    override fun getMixpanelUserId(): String {
        return mixpanelLogger.getUserId()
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