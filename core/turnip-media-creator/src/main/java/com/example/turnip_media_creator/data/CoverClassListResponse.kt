package com.example.turnip_media_creator.data

import androidx.annotation.Keep
import androidx.annotation.Nullable
import androidx.room.Entity
import androidx.room.PrimaryKey


@Keep
data class CoverClassListResponse(val data: List<CoverClassListBody>, val imageRequiredClassId : String, val textCoverClassId : String)


@Keep
const val COVER_CLASS_LIST_TABLE = "cover_class_list_table"

@Keep
@Entity(tableName = COVER_CLASS_LIST_TABLE)
data class CoverClassListBody(
    @PrimaryKey val id: String,
    val displayName: String,
    val activeIconUrl: String,
    val inActiveIconUrl: String,
    val gradient: String,
    @Nullable val backgroundUrl:String? ="",
    val defaultSelected: Boolean = false
)
