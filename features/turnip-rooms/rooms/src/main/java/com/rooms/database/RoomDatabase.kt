package com.rooms.database

import androidx.room.Database
import androidx.room.RoomDatabase
import gg.turnip.streamer.db.*



@Database(entities = [RoomIcons::class, ClubIcons::class], version = 1)
abstract class TurnipRoomDatabase : RoomDatabase() {

    abstract fun roomIconsDao() : RoomIconsDao

    abstract fun clubIconsDao() : ClubIconsDao

    suspend fun clearDatabase() {
        this@TurnipRoomDatabase.clearAllTables()
    }
}