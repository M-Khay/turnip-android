package gg.turnip.auth.network.data

import androidx.annotation.Keep

@Keep
data class GraduationInfo(val institute: Institute?, val graduationStatus: GraduationStatus):java.io.Serializable

@Keep
enum class GraduationStatus(val value: String) {
    GRADUATED("graduated"),
    STUDYING("studying")
}
@Keep
data class Institute(val instituteId:String?,val name:String, val shortForm:String?,val feedTagId:String?):java.io.Serializable
