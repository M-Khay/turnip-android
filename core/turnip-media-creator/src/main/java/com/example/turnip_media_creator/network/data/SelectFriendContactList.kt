package com.example.turnip_media_creator.network.data

import androidx.annotation.Keep

@Keep
data class SelectFriendContactList(val data: ContactListResponseBody)

@Keep
data class ContactListResponseBody(val contacts: List<ContactList>,  val inviteText:String,
                                         val inviteLink:String,
                                         val inviteImageUrl:String,
                                         val inviteRedeemedCount:Int?)

@Keep
data class ContactList(
    val _id: String,
    val phoneNumber: String,
    val userId: String,
    val createdAt: String,
    val favourite: Boolean,
    val name: String,
    val priority: Int,
    val followed:Boolean,
    var profileFollowState:String,
    var myFollowState:String,
    val private:Boolean,
    val onboarded:Boolean,
    val profileId:String,
    val userUploadedImage : String?
)