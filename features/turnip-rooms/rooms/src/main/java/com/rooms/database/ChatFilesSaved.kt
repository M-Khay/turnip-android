package com.rooms.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import gg.turnip.chat.ui.data.DownloadState

@Entity(tableName = "chat_files_saved_table")
data class ChatFilesSaved(
    @PrimaryKey()
    @ColumnInfo(name = "pushKey")
    val pushKey : String,

    @ColumnInfo(name="roomId")
    val roomId : String?,

    @ColumnInfo(name = "downloadState")
    val downloadState: String,


    @ColumnInfo(name = "localUri")
    val localUri: String

)