package com.rooms.firebaseDatabase.data

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.android.parcel.Parcelize

@Keep
data class PollInfoData(val _id : String = "", val club : String = "", val createdAt : String = "",
                        val responseCount : Int = 0, val room : String = "", val state : String = "",
                        val title : String = "", val updatedAt : String = "", val createdBy : CreatorInfo? = CreatorInfo(),
                        val options : HashMap<String,PollOptionInfo>? = hashMapOf(), var userResponse : UserOption = UserOption())

@Keep
data class CreatorInfo(val id : String = "", val name : String ="", val thumbnailUrl : String = "")

@Keep
@Parcelize
data class PollOptionInfo(val _id : String = "", val count : Int = 0, val text : String = "") : Parcelable

@Keep
data class UserOption(val option : String = "")

enum class PollState(val state : String){
    CREATED("Created"),
    ENDED("Ended"),
    DELETED("Deleted")
}