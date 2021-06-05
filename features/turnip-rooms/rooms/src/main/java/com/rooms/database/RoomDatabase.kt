package com.rooms.database

import androidx.room.Database
import androidx.room.RoomDatabase
import gg.turnip.streamer.db.*



@Database(entities = [RoomIcons::class, ClubIcons::class, ChatMessages::class], version = 3)
abstract class TurnipRoomDatabase : RoomDatabase() {

    abstract fun roomIconsDao() : RoomIconsDao

    abstract fun clubIconsDao() : ClubIconsDao

    abstract fun chatMessageDao() : ChatMessagesDao

    suspend fun clearDatabase() {
        this@TurnipRoomDatabase.clearAllTables()
    }
}