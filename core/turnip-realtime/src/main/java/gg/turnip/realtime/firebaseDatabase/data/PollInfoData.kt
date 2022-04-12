package com.rooms.firebaseDatabase.data

import androidx.annotation.Keep

@Keep
data class PollInfoData(val _id : String = "", val club : String = "", val createdAt : String = "",
                        val responseCount : Int = 0, val room : String = "", val state : String = "",
                        val title : String = "", val updatedAt : String = "", val createdBy : CreatorInfo? = CreatorInfo(),
                        val options : HashMap<String,PollOptionInfo>? = hashMapOf(), var userResponse : UserOption = UserOption())

@Keep
data class CreatorInfo(val id : String = "", val name : String ="", val thumbnailUrl : String = "")

@Keep
data class PollOptionInfo(val _id : String = "", val count : Int = 0, val text : String = "")

@Keep
data class UserOption(val option : String = "")

enum class PollState(val state : String){
    CREATED("Created"),
    ENDED("Ended"),
    DELETED("Deleted")
}