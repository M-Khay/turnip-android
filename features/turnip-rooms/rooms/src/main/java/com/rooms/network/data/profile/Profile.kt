package com.rooms.network.data.profile

import androidx.annotation.Keep
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey


@Keep
@Entity(tableName = "searched_profile_table")
data class Profile(
    @PrimaryKey()
    val _id: String,
    val profileId: String,
    val username: String,
    val name: String,
    val thumbnailUrl: String
)

//fun Profile.asMap(): Map<String, String> = Profile::class.memberProperties.associate { it.na to it.get(this) }

