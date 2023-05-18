package com.rooms.network.data.clubdetail

import com.google.errorprone.annotations.Keep

@Keep
data class AddBestiesRequestBody(val besties:List<AddBestiesBody>)

@Keep
data class AddBestiesBody(val phoneNumber: String?)