package gg.turnip.android.ui.onBoarding

import androidx.fragment.app.Fragment
import gg.turnip.android.util.MainAppModuleEventTracker

open class BaseOnboardingFragment(layout: Int) : Fragment(layout) {
    var pageViewTimeStamp: Long? = null
    var clickDismiss:Boolean = false
    var clickContinue:Boolean = false
    fun trackPageViewEvent(pageType: String ,extraProperties: Map<String, String>? = null) {
        pageViewTimeStamp = System.currentTimeMillis()
        MainAppModuleEventTracker(requireContext()).trackPageViewEvent(
            pageType,
            System.currentTimeMillis(),
            extraProperties
        )
    }

    fun trackPageViewEventDuration(pageType: String, extraProperties: Map<String, String>? = null) {
        MainAppModuleEventTracker(requireContext()).trackPageViewDuration(
            pageType,
            pageViewTimeStamp,
            extraProperties
        )
    }


    fun trackClickViewEvent(eventName: String, eventProperties: Map<String, String>? = null) {
        MainAppModuleEventTracker(requireContext()).trackClickEvent(
            eventName,
            eventProperties
        )
    }
}