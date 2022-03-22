package com.rooms.database

import androidx.room.Database
import androidx.room.RoomDatabase
import gg.turnip.streamer.db.*



@Database(entities = [RoomIcons::class, ClubIcons::class, ChatMessages::class,ChatFilesSaved::class], version = 5)
abstract class TurnipRoomDatabase : RoomDatabase() {

    abstract fun roomIconsDao() : RoomIconsDao

    abstract fun clubIconsDao() : ClubIconsDao

    abstract fun chatMessageDao() : ChatMessagesDao

    abstract fun chatFilesSavedDao() : ChatFileSavedDao

    suspend fun clearDatabase() {
        this@TurnipRoomDatabase.clearAllTables()
    }
}