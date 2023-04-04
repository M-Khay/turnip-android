package com.example.turnip_media_creator.network

import com.example.turnip_media_creator.network.data.SearchProfileForTagResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {

    @GET(ApiConstant.GET_PROFILE_LIST_FOR_SEARCH_TEXT)
    suspend fun getProfileListForSearchText(
        @Query("text") searchText: String,
    ): Response<SearchProfileForTagResponse>

}
