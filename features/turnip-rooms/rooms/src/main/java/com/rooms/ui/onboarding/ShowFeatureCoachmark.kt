package com.rooms.ui.onboarding

import gg.turnip.streamer.utils.Prefs

object ShowFeatureCoachmark {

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
    FEATURE_CUSTOM_OVERLAY("feature_custom_overlay"),
    BOTTOMSHEET_PROFILE_ONBOARDING("bs_profile_club"),
    COACHMARK_PROFILE_ICON("coachmark_icon_profile"),
    COACHMARK_PROFILE_CLUB_SETTINGS("coachmark_icon_profile_settings")
}
