package com.rooms.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_user_table")
data class ChatUser (
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id :String,

    @ColumnInfo(name = "name")
    val name : String,

    @ColumnInfo(name = "thumbnailImage")
    val thumbnailImage : String
)