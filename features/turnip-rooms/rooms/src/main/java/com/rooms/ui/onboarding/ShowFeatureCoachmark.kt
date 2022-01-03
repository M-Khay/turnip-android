package com.rooms.ui.onboarding

import gg.turnip.streamer.utils.Prefs

class ShowFeatureCoachmark {

    fun showNewFeatureCoachmark(featureName: FEATURE_NAME): Boolean{
        if(Prefs.getBoolean(featureName.value,true)){
            Prefs.putBoolean(featureName.value,false)
            return true
        }
        return false
    }

}
enum class FEATURE_NAME(val value: String){
    FEATURE_DONATION("feature_donation"),
    FEATURE_CUSTOM_OVERLAY("feature_custom_overlay")
}
