package gg.turnip.android.network.data.onboarding

import androidx.annotation.Keep

@Keep
data class OnboardingVersionResponse(val data : OnboardingVersionResponseBody)

@Keep
data class OnboardingVersionResponseBody(val geo:GeoDetails, val features:OnboardingFeatures)

// here country code is the country name code.
@Keep
data class GeoDetails(val countryCode: String, val city : String)

@Keep
data class OnboardingFeatures(val onBoardingVersion :String)

@Keep
enum class OnboardingVersions(val value :String){
    V0("v0"),
    V1("v1")
}
