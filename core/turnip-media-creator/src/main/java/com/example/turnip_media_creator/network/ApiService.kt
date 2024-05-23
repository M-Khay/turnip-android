package com.example.turnip_media_creator.network

import com.example.turnip_media_creator.data.*
import com.example.turnip_media_creator.network.data.ImageSearchResponse
import com.example.turnip_media_creator.network.data.SKUResponseData
import com.example.turnip_media_creator.network.data.SearchProfileForTagResponse
import com.example.turnip_media_creator.network.data.SelectFriendContactList
import com.example.turnip_media_creator.network.data.SubscribeProRequest
import com.example.turnip_media_creator.network.data.SubscribeProResponse
import com.example.turnip_media_creator.network.data.ValidateCoverRequest
import com.example.turnip_media_creator.network.data.ValidateCoverResponse
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming
import retrofit2.http.Url

interface ApiService {
    @GET(ApiConstant.GET_PROFILE_LIST_FOR_SEARCH_TEXT)
    suspend fun getProfileListForSearchText(
        @Query("text") searchText: String,
    ): Response<SearchProfileForTagResponse>

    @GET(ApiConstant.GET_IMAGE_SEARCH_RESULTS)
    suspend fun getSearchResultForImage(
        @Query("text") text: String,
        @Query("limit") limit: Int,
        @Query("offset") offset: Int
    ): Response<ImageSearchResponse>

    @Streaming
    @GET
    suspend fun downloadFile(@Url fileUrl: String): Response<ResponseBody>

    @GET(ApiConstant.GET_STICKER_SEARCH_RESULTS)
    suspend fun getStickerListForKeyword(
        @Query("text") searchText: String,
    ): Response<SearchedStickerResponse>

    @GET(ApiConstant.FRIEND_CONTACT_LIST)
    suspend fun getFriendContactList(): Response<SelectFriendContactList>

    @POST(ApiConstant.SUBSCRIBE_PRO)
    suspend fun proSubscribed(
        @Body request: SubscribeProRequest
    ) : Response<SubscribeProResponse>

    @GET(ApiConstant.GET_SKUS)
    suspend fun getSkuForType(
        @Query("type") type : String
    ) : Response<SKUResponseData>

    @POST(ApiConstant.VALIDATE_COVER)
    suspend fun validateCover(
        @Body request : ValidateCoverRequest
    ) : Response<ValidateCoverResponse>

     @GET(ApiConstant.COVER_CATEGORY_LIST_FOR_CLASS)
    suspend fun getCoverCategoryListForCoverClass(
         @Path("coverClassId") coverClassId: String?,
         @Query("startToken") startToken: String?
    ): Response<CategoryListForCoverClassResponse>

     @GET(ApiConstant.COVER_LIST_FOR_CATEGORY)
    suspend fun getCoverListForCoverCategory(
         @Path("categoryId") categoryId: String?,
         @Query("startToken") startToken: String?,
         @Query("limit") limit: Int
    ): Response<CoverListForCategoryResponse>

    @GET(ApiConstant.COVER_DETAILS)
    suspend fun getCoverDetails(
        @Path("coverId") coverId: String?,
    ): Response<CoverDetailsResponse>

    @GET(ApiConstant.GET_STICKERS)
    suspend fun getStickers(): Response<CustomZapAssetsResponse>

}
