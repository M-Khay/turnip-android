package com.rooms.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages_table")
data class ChatMessages (
    @PrimaryKey(autoGenerate = true)
    val id : Int,

    @ColumnInfo(name = "message")
    val message : String?,

    @ColumnInfo(name = "user_id")
    val userId :String?,

    @ColumnInfo(name = "user_name")
    val userName : String?
)