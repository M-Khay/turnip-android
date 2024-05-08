package gg.turnip.android.network.data.onboarding

import androidx.annotation.Keep
import gg.turnip.auth.network.data.Institute

@Keep
data class OnboardUserRequest(
    val name: String,
//    val username: String,
    val profilePicUrl: String,
    val graduationStatus:String?,
    val institute: Institute?,
    val birthDate:Long?,
    val referrer : String?,
    val gender : String?,
    val acquisitionData : Map<String,String>?
)

@Keep
data class UpdateUserGender(val gender : String?)
