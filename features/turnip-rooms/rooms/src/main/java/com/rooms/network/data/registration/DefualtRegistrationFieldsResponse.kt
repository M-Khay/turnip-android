package com.rooms.network.data.registration

import androidx.annotation.Keep
import com.rooms.network.data.roomdetails.RegistrationTemplate

@Keep
data class AllRegistrationFieldsResponse(val data: AllRegistrationValues)

@Keep
data class AllRegistrationValues(val registrationTemplate: RegistrationTemplate?)