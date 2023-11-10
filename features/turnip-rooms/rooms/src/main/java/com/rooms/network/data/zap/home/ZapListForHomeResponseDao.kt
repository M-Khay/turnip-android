package com.rooms.network.data.zap.home

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rooms.network.data.zap.ZapListForHome

@Dao
interface ZapListForHomeResponseDao {
    @Query("Select * FROM friends_zap_list_table")
    suspend fun getZapListForHome(): List<ZapListForHome?>?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveZapListForHome(zapListForHome: ZapListForHome)

    @Query("DELETE FROM friends_zap_list_table")
    fun deleteAllSavedZapListForHome()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveNextPageZapListForHome(zapListForHome: ZapListForHome)

}