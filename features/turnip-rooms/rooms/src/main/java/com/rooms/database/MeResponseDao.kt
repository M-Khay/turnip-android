package com.rooms.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy.REPLACE
import androidx.room.Query
import com.rooms.network.remote.data.MeResponse

@Dao
interface MeResponseDao {
    @Query("Select * FROM me_response_table")
    suspend fun getMeResponse(): MeResponse?

    @Insert(onConflict = REPLACE)
    suspend fun saveMeResponse(meResponse: MeResponse)

}