package gg.turnip.android.network.data.onboarding

import androidx.annotation.Keep

@Keep
data class CheckUserHandleResponse(val data: CheckUserHandleResponseBody)

@Keep
data class CheckUserHandleResponseBody(val valid:Boolean,val reason: String, val username: String)


