package com.rooms.database.zapReaction

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

const val REACTIONS_TABLE = "zap_reactions"

@Entity(tableName = REACTIONS_TABLE)
data class ZapReactionItem(
    @PrimaryKey val id : String,
    @ColumnInfo(name = "name") val name : String,
    @ColumnInfo(name = "tag") val tag : String,
    @ColumnInfo(name = "thumbnail_url") val thumbnailUrl : String,
    @ColumnInfo(name = "score") val score : Int,
    @ColumnInfo(name = "url") val url : String,
    @ColumnInfo(name = "file_path") val filePath : String,
    @ColumnInfo(name = "downloaded") val downloaded : Boolean,
)