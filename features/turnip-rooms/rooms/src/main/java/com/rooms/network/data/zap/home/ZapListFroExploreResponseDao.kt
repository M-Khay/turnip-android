package com.rooms.network.data.zap.home

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rooms.network.data.zap.ZapListForExplore

@Dao
interface ZapListFroExploreResponseDao {
    @Query("Select * FROM explore_zap_list_table")
    suspend fun getZapListForExplore(): List<ZapListForExplore?>?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveZapListForExplore(zapListForHome: ZapListForExplore)

    @Query("DELETE FROM explore_zap_list_table")
    fun deleteAllSavedZapListForExplore()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveNextPageZapListForExplore(zapListForHome: ZapListForExplore)

}
