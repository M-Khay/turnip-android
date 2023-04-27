package com.example.turnip_media_creator.data

import androidx.annotation.Keep

@Keep
data class Profile(
    val _id: String,
    val profileId: String,
    val username: String,
    val name: String,
    val thumbnailUrl: String,
    val source: String?
): BaseMetaData()

enum class ProfileSource(val value:String){
    CONTACT("contacts")
}