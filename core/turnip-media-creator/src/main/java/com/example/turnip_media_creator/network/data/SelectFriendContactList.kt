package com.example.turnip_media_creator.network.data

import androidx.annotation.Keep

@Keep
data class SelectFriendContactList(val data: ContactListResponseBody)

@Keep
data class ContactListResponseBody(
    val contacts: List<ContactList>,
    val inviteText: String,
    val inviteLink: String,
    val inviteImageUrl: String,
    val inviteRedeemedCount: Int?,
    val userUploadedImage: String?
)

@Keep
data class ContactList(
    val _id: String,
    val phoneNumber: String,
    val userId: String,
    val name: String,
    val profileId: String,
    var userUploadedImage: String?,
    val priority: Int,
    )