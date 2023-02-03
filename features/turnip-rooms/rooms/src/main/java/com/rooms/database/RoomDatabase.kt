package com.rooms.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.rooms.database.zapReaction.ZapReactionItem
import com.rooms.database.zapReaction.ZapReactionsDao
import com.rooms.network.data.profile.Profile


@Database(entities = [RoomIcons::class, ClubIcons::class, ChatMessages::class,ChatFilesSaved::class, Profile::class, ZapReactionItem::class], version = 8)
abstract class TurnipRoomDatabase : RoomDatabase() {

    abstract fun roomIconsDao() : RoomIconsDao

    abstract fun clubIconsDao() : ClubIconsDao

    abstract fun chatMessageDao() : ChatMessagesDao

    abstract fun chatFilesSavedDao() : ChatFileSavedDao

    abstract fun searchedProfileDao() : SearchedProfileDao

    abstract fun zapReactionsDao() : ZapReactionsDao

    suspend fun clearDatabase() {
        this@TurnipRoomDatabase.clearAllTables()
    }
}