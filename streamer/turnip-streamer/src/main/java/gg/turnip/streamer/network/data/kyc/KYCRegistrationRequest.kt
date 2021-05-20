package gg.turnip.streamer.network.data.kyc

import androidx.annotation.Keep

@Keep
data class KYCRegistrationRequest(val data : KYCMetaData)

@Keep
data class KYCMetaData(val pan : String,val panName : String,val phone : String, val dob : String,
                       val accountName : String, val bankAccount : String,val ifsc : String )