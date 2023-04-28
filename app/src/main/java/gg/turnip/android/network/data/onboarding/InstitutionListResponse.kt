package gg.turnip.android.network.data.onboarding

import androidx.annotation.Keep

@Keep
data class InstitutionListResponse(val institute: List<InstituteInfo>)

@Keep
data class InstituteInfo(
    val _id: String?,
    val name: String,
    val city: String?,
    val memberCount: String?,
    val state: String?,
    val location: String?,

)
