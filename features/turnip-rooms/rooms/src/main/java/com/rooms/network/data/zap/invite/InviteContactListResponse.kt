package com.rooms.network.data.zap.invite

import androidx.annotation.Keep

@Keep
data class InviteContactListResponse(val data: InviteContactListResponseBody)

@Keep
data class InviteContactListResponseBody(val contacts: List<InviteContactList>,  val inviteText:String,
                                         val inviteLink:String,
                                         val inviteImageUrl:String,
                                         val inviteRedeemedCount:Int?)

@Keep
data class InviteContactList(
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


)