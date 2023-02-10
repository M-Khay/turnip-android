package com.example.turnip_media_creator.network

import com.example.turnip_media_creator.network.data.ImageSearchResponse
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {

    @GET(ApiConstant.GET_IMAGE_SEARCH_RESULTS)
    suspend fun getSearchResultForImage(
        @Query("text") text: String,
        @Query("limit") limit: Int,
        @Query("offset") offset: Int
    ): Response<ImageSearchResponse>
}