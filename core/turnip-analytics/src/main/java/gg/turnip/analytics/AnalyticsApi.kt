package gg.turnip.analytics

import android.content.Context
import org.json.JSONObject
import java.util.Currency

interface AnalyticsApi {
    fun register(context: Context)

    fun setScreen(context: Context, category: String, name: String)

    fun setScreen(context: Context, category: String, name: String, property: Property?)

    fun setAlias(context: Context, newId: String)

    fun setIdentify(context: Context, newId: String)

    fun setIdentify(context: Context, newId: String, traits: List<Trait>)

    fun track(context: Context, name: String)

    fun trackInstallAttribute(
        context: Context,
        name: String,
        utm_campaign: String,
        utm_source: String,
        utm_medium: String,
        properties: List<Property>
    )

    fun track(context: Context, name: String, property: Property)

    fun track(context: Context, name: String, properties: List<Property>)

    fun reset(context: Context)

    fun trackOnFirebase(context: Context, name: String, property: Property?)
    fun trackOnFirebase(context: Context, name: String, property: List<Property>)

    fun trackOnFacebook(context: Context,name: String)

    fun trackPurchaseOnFacebook(context: Context, amount : Int,currency : Currency)

    fun setMixpanelUserID(userId : String)
    fun setMixPanelUserProperty(userPropertyMap:Map<String,String?>)
    fun setMixPanelUserPropertyOnce(userPropertyMap:Map<String,String?>)
    fun trackOnMixpanel(event : String, properties : JSONObject)

    fun optInMixpanel(optIn: Boolean,context: Context)
    fun setMixPanelUserObjectOnce(key: String, value: Map<String,String>)
}

data class Trait(val key: String, val value: String)
data class Property(val key: String, val value: String)
