package com.rooms.database.zapReaction

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ZapReactionsDao {

    @Query("Select * FROM $REACTIONS_TABLE WHERE downloaded = ${true}")
    suspend fun getAll() : List<ZapReactionItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveReactionsItems(list : List<ZapReactionItem>)

    @Query("DELETE FROM $REACTIONS_TABLE")
    suspend fun deleteAll()

    @Query("UPDATE $REACTIONS_TABLE SET downloaded=:state WHERE id = :id")
    suspend fun updateReactionDownloadState(id : String, state : Boolean = true)

}