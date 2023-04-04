package com.example.turnip_media_creator.network.data

import androidx.annotation.Keep
import kotlin.reflect.full.memberProperties

@Keep
data class SearchProfileForTagResponse(val profiles: List<Profile>)

@Keep
data class Profile(
    val _id: String,
    val profileId: String,
    val username: String,
    val name: String,
    val thumbnailUrl: String,
    val source: String?
)
@Keep
data class TaggedProfile(
    val profileId: String,
    val username: String,
    val name: String,
    val thumbnailUrl: String,
    val source: String?
)


fun Profile.asMap(): Map<String, String> =
    Profile::class.memberProperties.associate { it.name to (it.get(this)?:"") as String }