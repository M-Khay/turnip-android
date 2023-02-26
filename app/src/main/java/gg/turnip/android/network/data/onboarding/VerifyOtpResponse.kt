package gg.turnip.android.network.data.onboarding

import androidx.annotation.Keep
import gg.turnip.streamer.ui.streamSetup.gameSelect.FeatureFlags

@Keep
data class VerifyOtpResponse(val data: VerifyOtpResponseBody)

@Keep
data class VerifyOtpResponseBody(
    val error: String?,
    val verified: Boolean,
    val user: OnboardingUser,
    val newUser: Boolean,
    val accessToken: String,
    val firebaseToken: String,
    val contactList:String
)

@Keep
data class OnboardingUser(
    val featureFlags: FeatureFlags,
    val firstName: String,
    val emailVerified: Boolean,
    val _id: String,
    val onboarded: Boolean,
    val id: String
)


@Keep
enum class OTPErrorResponseCode(val errorCode : String){
    OTP_EXPIRED("OTP_EXPIRED"),
    INCORRECT_OTP("INCORRECT_OTP"),
    OTP_VERIFICATION_LIMIT_REACHED("OTP_VERIFICATION_LIMIT_REACHED"),
    OTP_GENERATION_LIMIT_REACHED("OTP_GENERATION_LIMIT_REACHED"),
    OTP_NOT_GENERATED("OTP_NOT_GENERATED")

}

@Keep
enum class ContactListSharingPreference(val value : String){
    MANDATORY("mandatory"),
    SYNCED("synced"),
    OPTIONAL("optional"),
}