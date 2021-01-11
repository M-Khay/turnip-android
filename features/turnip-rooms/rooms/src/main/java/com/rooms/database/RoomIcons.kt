package com.rooms.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "room_icons_table")
data class RoomIcons(
    @PrimaryKey(autoGenerate = true)
    val id: Int,

    @ColumnInfo(name = "activeDrawable")
    val activeDrawable: String,

    @ColumnInfo(name = "inactiveDrawable")
    val inactiveDrawable: String
)
