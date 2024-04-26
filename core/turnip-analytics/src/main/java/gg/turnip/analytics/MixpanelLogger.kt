package gg.turnip.analytics

import android.content.Context
import android.util.Log
import com.mixpanel.android.mpmetrics.MixpanelAPI
import org.json.JSONObject

class MixpanelLogger {

    private var mMixpanel: MixpanelAPI? = null

    fun createInstance(context: Context) {
        optInTracking(true,context)
        mMixpanel = MixpanelAPI.getInstance(context, MIXPANEL_API_TOKEN,true)
    }

    fun optInTracking(optIn : Boolean, context: Context) {
        Log.d("MIXPANEL", "optInTracking: $optIn")
        if (optIn || true) {
            if (mMixpanel == null) {
                mMixpanel = MixpanelAPI.getInstance(context, MIXPANEL_API_TOKEN,true)
            }
            mMixpanel?.optInTracking()
        } else {
            mMixpanel?.optOutTracking()
        }
    }

    fun setUserId(userId : String) {
        mMixpanel?.identify(userId)
    }

    fun setUserProperties(userProperties :Map<String, String?>){
        mMixpanel?.people?.setMap(userProperties)
    }

    fun setUserPropertiesOnce(userProperties :Map<String, String?>){
        mMixpanel?.people?.setOnceMap(userProperties)
    }

    fun setUserPropertiesObjectOnce(value: JSONObject) {
        mMixpanel?.people?.setOnce(value)
    }

    fun track(event : String, properties : JSONObject) {
        mMixpanel?.track(event,properties)
    }

    fun getUserId(): String {
        return mMixpanel?.distinctId ?: ""
    }

    fun flushAllEvents() {
        mMixpanel?.flush()
    }

    companion object {
        const val MIXPANEL_API_TOKEN = "0a612681e09e484697bf9c26ed9d884f"
    }
}