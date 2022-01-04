package com.rooms.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages_table")
data class ChatMessages (
    @PrimaryKey(autoGenerate = true)
    val id : Int,

    @ColumnInfo(name="roomId")
    val roomId : String?,

    @ColumnInfo(name = "message")
    val message : String?,

    @ColumnInfo(name = "time")
    val timeStamp : Long?,

    @ColumnInfo(name = "profile_pic")
    val profilePic :String?,

    @ColumnInfo(name = "user_name")
    val userName : String?,

    @ColumnInfo(name = "push_key")
    val pushKey : String?,

    @ColumnInfo(name = "deleted")
    val deleted : Boolean?

)