package gg.turnip.android.network.data.onboarding

import gg.turnip.streamer.ui.streamSetup.gameSelect.FeatureFlags

data class VerifyOtpResponse(val data: VerifyOtpResponseBody)

data class VerifyOtpResponseBody(
    val verified: Boolean,
    val user: OnboardingUser,
    val newUser: Boolean,
    val accessToken: String,
    val firebaseToken: String
)

data class OnboardingUser(
    val featureFlags: FeatureFlags,
    val firstName: String,
    val emailVerified: Boolean,
    val _id: String,
    val onboarded: String,
    val id: String
)

