package com.rooms.network.data.clubdetail

import androidx.annotation.Keep


@Keep
data class AddBestiesRequestBody(val besties:List<AddBestiesBody>)

@Keep
data class AddBestiesBody(val phoneNumber: String?)