package gg.turnip.streamer.utils

import gg.turnip.auth.util.Prefs

object OnboardingUtil  {

    const val CUSTOM_OVERLAY_ONBOARED = "CUSTOM_OVERLAY_ONBOARED"

    fun showBoardedCustomOverlay() : Boolean{
        return Prefs.getBoolean(CUSTOM_OVERLAY_ONBOARED, false)
    }

    fun onCustomOverlayOnboarded() {
        Prefs.putBoolean(CUSTOM_OVERLAY_ONBOARED,true)
    }
}