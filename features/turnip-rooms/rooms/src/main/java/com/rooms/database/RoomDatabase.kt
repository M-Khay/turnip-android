package com.rooms.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.rooms.database.zapReaction.ZapReactionItem
import com.rooms.database.zapReaction.ZapReactionsDao
import com.rooms.network.data.profile.Profile
import com.rooms.network.data.zap.ZapListForExplore
import com.rooms.network.data.zap.ZapListForHome
import com.rooms.network.data.zap.home.ZapListForHomeConvertor
import com.rooms.network.data.zap.home.ZapListForHomeResponseDao
import com.rooms.network.data.zap.home.ZapListFroExploreResponseDao
import com.rooms.network.remote.data.MeResponse
import com.rooms.network.remote.data.MeResponseConvertor


@Database(entities = [RoomIcons::class, ClubIcons::class, ChatMessages::class,ChatFilesSaved::class, Profile::class, ZapReactionItem::class,MeResponse::class, ZapListForHome::class,ZapListForExplore::class], version = 12)
@TypeConverters(MeResponseConvertor::class,ZapListForHomeConvertor::class)
abstract class TurnipRoomDatabase : RoomDatabase() {

    abstract fun roomIconsDao() : RoomIconsDao

    abstract fun clubIconsDao() : ClubIconsDao

    abstract fun chatMessageDao() : ChatMessagesDao

    abstract fun chatFilesSavedDao() : ChatFileSavedDao

    abstract fun searchedProfileDao() : SearchedProfileDao

    abstract fun zapReactionsDao() : ZapReactionsDao
    abstract fun meResponseDao() : MeResponseDao
    abstract fun zapListForHomeResponseDao() : ZapListForHomeResponseDao
    abstract fun zapListForExploreResponseDao() : ZapListFroExploreResponseDao

    suspend fun clearDatabase() {
        this@TurnipRoomDatabase.clearAllTables()
    }
}