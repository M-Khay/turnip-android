package com.rooms.database

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rooms.network.data.profile.Profile

@Dao
interface SearchedProfileDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertSearchedProfile(profile: Profile)

    @Query("Select * FROM searched_profile_table")
    fun getRecentlySearedProfileObserver(): LiveData<List<Profile>>

    @Query("Select * FROM searched_profile_table")
    fun getRecentlySearedProfileList():List<Profile>

    @Query("DELETE FROM searched_profile_table")
    fun deleteAllSearchedProfiles()

    @Query("DELETE FROM searched_profile_table WHERE profileId==:profileId")
    fun deleteSearchedProfiles(profileId :String)

}
