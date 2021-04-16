package com.rooms.network.data.registration

import com.rooms.network.data.roomdetails.RegistrationTemplate

data class AllRegistrationFieldsResponse(val data: AllRegistrationValues)

data class AllRegistrationValues(val registrationTemplate: RegistrationTemplate?)