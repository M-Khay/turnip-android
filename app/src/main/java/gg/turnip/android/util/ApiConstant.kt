package gg.turnip.android.util

import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers

object ApiConstant {
    const val SYNC_FCM_TOKEN = "/api/v1/users/token"
    const val ENABLE_FEATURE = "/api/v1/users/edit_features"
    const val GENERATE_OTP = "/api/v1/otp/request-otp"
    const val RESEND_OTP = "/api/v1/otp/resend-otp"
    const val VERIFY_OTP = "/api/v1/otp/verify-otp"
    const val ONBOARD_USER = "/api/v1/users/onboard"
    const val CHECK_USER_HANDLE = "/api/v1/clubs/validate/handle"
    const val INSTITUTE_LIST = "/api/v1/search/institute"
    const val ADD_BESTIES = "/api/v1/clubs/friends/besties"
    const val GET_ONBOARDED_USERS = "/api/v1/users/institute/onboarded"
    const val GET_COVER_CLASS_LIST = "/api/v1/covers/class/list"
    const val SYNC_CONTACT = "/api/v1/contact"
    const val GET_UPLOAD_URL = "/api/v1/uploadUrl"
    const val PRE_BOARD = "/api/v1/settings/pre-board"
    const val LOGOUT = "/api/v1/users/logout"
    const val FOLLOW_PROFILE_RECOMMENDATION = "/api/v1/clubs/recommended/profiles"
    const val FOLLOW_SELECTED_USERS_FROM_RECOMMENDATION = "/api/v1/clubs/follow/multi"
    const val UPDATE_CLUB_DETAILS = "/api/v1/clubs/{clubId}"

    val context = Dispatchers.IO + CoroutineExceptionHandler { _, t ->
        t.printStackTrace()
    }
}