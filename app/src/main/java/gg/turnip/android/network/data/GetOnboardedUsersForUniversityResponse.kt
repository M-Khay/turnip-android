package gg.turnip.android.network.data

import androidx.annotation.Keep

@Keep
data class GetOnboardedUsersForUniversityResponse(val data: GetOnboardedUsersForUniversityResponseBody)

@Keep
data class GetOnboardedUsersForUniversityResponseBody(
    val profiles: List<OnboardedUserProfiles>,
    val profileText: String,
    val instituteText: String
)

@Keep
data class OnboardedUserProfiles(val thumbnailUrl: String)


