package com.example.turnip_media_creator.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.turnip_media_creator.data.CoverClassListBody
import com.example.turnip_media_creator.data.CoverListForCategoryBody

@Database(entities = [CoverClassListBody::class], version = 3)
abstract  class MediaCreatorDatabase  : RoomDatabase() {

    abstract fun coverClassListDao():CoverClassListDao
}