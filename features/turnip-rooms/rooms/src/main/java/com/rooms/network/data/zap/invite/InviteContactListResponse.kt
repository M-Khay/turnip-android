package com.rooms.network.data.zap.invite

import androidx.annotation.Keep

@Keep
data class InviteContactListResponse(val data: InviteContactListResponseBody)

@Keep
data class InviteContactListResponseBody(val contacts: List<InviteContactList>)

@Keep
data class InviteContactList(
    val _id: String,
    val phoneNumber: String,
    val userId: String,
    val createdAt: String,
    val favourite: Boolean,
    val name: String,
    val priority: Int,
    val platform:String
)