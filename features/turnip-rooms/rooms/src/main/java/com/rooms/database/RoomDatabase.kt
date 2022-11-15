package com.rooms.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.rooms.network.data.profile.Profile
import gg.turnip.streamer.db.*



@Database(entities = [RoomIcons::class, ClubIcons::class, ChatMessages::class,ChatFilesSaved::class, Profile::class], version = 7)
abstract class TurnipRoomDatabase : RoomDatabase() {

    abstract fun roomIconsDao() : RoomIconsDao

    abstract fun clubIconsDao() : ClubIconsDao

    abstract fun chatMessageDao() : ChatMessagesDao

    abstract fun chatFilesSavedDao() : ChatFileSavedDao

    abstract fun searchedProfileDao() : SearchedProfileDao

    suspend fun clearDatabase() {
        this@TurnipRoomDatabase.clearAllTables()
    }
}